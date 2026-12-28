package com.novabuild.ai.data.remote

import com.google.gson.Gson
import com.google.gson.JsonObject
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
    private val getTimeoutSeconds: () -> Int
) {
    private val gson = Gson()
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    private fun buildClient(): OkHttpClient {
        val timeout = getTimeoutSeconds().toLong().coerceIn(15L, 120L)
        return OkHttpClient.Builder()
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .readTimeout(timeout, TimeUnit.SECONDS)
            .writeTimeout(timeout, TimeUnit.SECONDS)
            .build()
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
                val messages = com.google.gson.JsonArray().apply {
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
                        errJson.getAsJsonObject("error")?.get("message")?.asString ?: bodyStr
                    } catch (_: Exception) {
                        bodyStr
                    }
                    return@withContext Result.failure(Exception("Error [${response.code}]: $errorMsg"))
                }
                val json = gson.fromJson(bodyStr, JsonObject::class.java)
                val choices = json.getAsJsonArray("choices")
                if (choices != null && choices.size() > 0) {
                    val firstChoice = choices[0].asJsonObject
                    val messageObj = firstChoice.getAsJsonObject("message")
                    val content = messageObj.get("content")?.asString.orEmpty()
                    Result.success(content)
                } else {
                    Result.failure(Exception("Invalid or empty response structure from bansos.gratis"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun testGithubToken(token: String, owner: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://api.github.com/user")
                .header("Authorization", "Bearer ${token.trim()}")
                .header("Accept", "application/vnd.github.v3+json")
                .get()
                .build()

            buildClient().newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Result.success("GitHub Token valid. Connected as authenticated user.")
                } else {
                    Result.failure(Exception("GitHub HTTP ${response.code}: Check your PAT and permissions."))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun cleanUrl(url: String): String {
        return url.trim().trimEnd('/')
    }
}
