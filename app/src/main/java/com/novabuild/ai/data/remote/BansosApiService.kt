package com.novabuild.ai.data.remote

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.novabuild.ai.data.preferences.PreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class BansosApiService(
    private val getBaseUrl: () -> String,
    private val getApiKey: () -> String,
    private val getTimeoutSeconds: () -> Int,
    private val getTimeoutMinutes: (() -> Int)? = null
) {
    private val gson = Gson()
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(PreferenceManager.DEFAULT_REQUEST_TIMEOUT_MINUTES.toLong(), TimeUnit.MINUTES)
        .writeTimeout(PreferenceManager.DEFAULT_REQUEST_TIMEOUT_MINUTES.toLong(), TimeUnit.MINUTES)
        .build()

    private fun resolveTimeoutMinutes(): Long {
        val rawMinutes = getTimeoutMinutes?.invoke()
            ?: PreferenceManager.getRequestTimeoutMinutes()
        return rawMinutes.coerceIn(
            PreferenceManager.MIN_REQUEST_TIMEOUT_MINUTES,
            PreferenceManager.MAX_REQUEST_TIMEOUT_MINUTES
        ).toLong()
    }

    private fun buildClient(): OkHttpClient {
        val minutes = resolveTimeoutMinutes()
        return okHttpClient.newBuilder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(minutes, TimeUnit.MINUTES)
            .writeTimeout(minutes, TimeUnit.MINUTES)
            .build()
    }

    private fun cleanUrl(raw: String): String {
        return raw.trim().trimEnd('/')
    }

    suspend fun fetchModels(): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val url = cleanUrl(getBaseUrl()) + "/models"
            val request = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer ${getApiKey().trim()}")
                .get()
                .build()

            buildClient().newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
                }
                val bodyStr = response.body?.string().orEmpty()
                val json = gson.fromJson(bodyStr, JsonObject::class.java)
                    ?: return@withContext Result.failure(Exception("Empty JSON response from /models"))
                val dataArray = json.getAsJsonArray("data")
                val list = mutableListOf<String>()
                if (dataArray != null) {
                    for (elem in dataArray) {
                        if (elem.isJsonObject && elem.asJsonObject.has("id")) {
                            list.add(elem.asJsonObject.get("id").asString)
                        }
                    }
                }
                Result.success(list)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createChatCompletion(
        model: String,
        systemPrompt: String,
        userPrompt: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = cleanUrl(getBaseUrl()) + "/chat/completions"
            val payload = JsonObject().apply {
                addProperty("model", model)
                val messages = JsonArray().apply {
                    add(JsonObject().apply {
                        addProperty("role", "system")
                        addProperty("content", systemPrompt)
                    })
                    add(JsonObject().apply {
                        addProperty("role", "user")
                        addProperty("content", userPrompt)
                    })
                }
                add("messages", messages)
                addProperty("temperature", 0.7)
                addProperty("max_tokens", 4096)
            }

            val request = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer ${getApiKey().trim()}")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()

            buildClient().newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errorMsg = try {
                        val errJson = gson.fromJson(bodyStr, JsonObject::class.java)
                        errJson?.getAsJsonObject("error")?.get("message")?.asString ?: bodyStr
                    } catch (_: Exception) {
                        bodyStr
                    }
                    return@withContext Result.failure(Exception("Error [${response.code}]: $errorMsg"))
                }
                val json = gson.fromJson(bodyStr, JsonObject::class.java)
                    ?: return@withContext Result.failure(Exception("Empty JSON response from /chat/completions"))
                val choices = json.getAsJsonArray("choices")
                if (choices == null || choices.size() == 0) {
                    return@withContext Result.failure(Exception("No completion choices returned by $model"))
                }
                val messageObj = choices[0].asJsonObject.getAsJsonObject("message")
                val content = messageObj?.get("content")?.asString.orEmpty()
                if (content.isBlank()) {
                    return@withContext Result.failure(Exception("Empty response content returned by $model"))
                }
                Result.success(content)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
