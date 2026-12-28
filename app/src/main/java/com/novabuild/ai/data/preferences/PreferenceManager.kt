package com.novabuild.ai.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.novabuild.ai.data.model.ColorIntensity
import com.novabuild.ai.data.model.ProjectItem

class PreferenceManager(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    init {
        cachedPrefs = prefs
    }

    companion object {
        const val PREFS_NAME = "nova_build_ai_prefs"

        private const val KEY_BANSOS_KEY = "bansos_api_key"
        private const val KEY_BASE_URL = "bansos_base_url"
        private const val KEY_GITHUB_TOKEN = "github_pat"
        private const val KEY_GITHUB_OWNER = "github_owner"
        private const val KEY_ACTIVE_MODEL = "active_model_id"
        private const val KEY_MODEL_PRIORITY = "model_priority_json"
        private const val KEY_AUTO_FALLBACK = "auto_fallback_enabled"
        private const val KEY_AUTO_FIX_CI = "auto_fix_ci_enabled"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_TIMEOUT_MODE = "timeout_mode_seconds"
        const val KEY_REQUEST_TIMEOUT_MINUTES = "request_timeout_minutes"
        private const val KEY_THEME_START_COLOR = "theme_start_color"
        private const val KEY_THEME_END_COLOR = "theme_end_color"
        private const val KEY_THEME_INTENSITY = "theme_intensity"
        private const val KEY_PROJECTS = "saved_projects_json"

        const val DEFAULT_REQUEST_TIMEOUT_MINUTES = 10
        const val MIN_REQUEST_TIMEOUT_MINUTES = 1
        const val MAX_REQUEST_TIMEOUT_MINUTES = 60

        val DEFAULT_12_MODELS = listOf(
            "claude-opus-5.5",
            "gpt-6.3-astra",
            "gemini-4-carbon",
            "claude-fable-5.2",
            "gpt-6.2-sol",
            "qwen4-max",
            "kimi-k3.1-pro",
            "glm-5.4",
            "minimax-m4",
            "gemini-4-neon",
            "deepseek-v4.1-flash-1214",
            "deepseek-v4.1-flash-1017"
        )

        @Volatile
        private var cachedPrefs: SharedPreferences? = null

        fun getRequestTimeoutMinutes(): Int {
            return (cachedPrefs?.getInt(KEY_REQUEST_TIMEOUT_MINUTES, DEFAULT_REQUEST_TIMEOUT_MINUTES)
                ?: DEFAULT_REQUEST_TIMEOUT_MINUTES)
                .coerceIn(MIN_REQUEST_TIMEOUT_MINUTES, MAX_REQUEST_TIMEOUT_MINUTES)
        }

        fun getRequestTimeoutMinutes(context: Context): Int {
            val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            cachedPrefs = sp
            return sp.getInt(KEY_REQUEST_TIMEOUT_MINUTES, DEFAULT_REQUEST_TIMEOUT_MINUTES)
                .coerceIn(MIN_REQUEST_TIMEOUT_MINUTES, MAX_REQUEST_TIMEOUT_MINUTES)
        }

        fun setRequestTimeoutMinutes(context: Context, minutes: Int): Int {
            val clamped = minutes.coerceIn(MIN_REQUEST_TIMEOUT_MINUTES, MAX_REQUEST_TIMEOUT_MINUTES)
            val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            cachedPrefs = sp
            sp.edit().putInt(KEY_REQUEST_TIMEOUT_MINUTES, clamped).apply()
            return clamped
        }
    }

    var bansosApiKey: String
        get() = prefs.getString(KEY_BANSOS_KEY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_BANSOS_KEY, value).apply()

    var baseUrl: String
        get() = prefs.getString(KEY_BASE_URL, "https://bansos.gratis/v1") ?: "https://bansos.gratis/v1"
        set(value) = prefs.edit().putString(KEY_BASE_URL, value).apply()

    var githubToken: String
        get() = prefs.getString(KEY_GITHUB_TOKEN, "") ?: ""
        set(value) = prefs.edit().putString(KEY_GITHUB_TOKEN, value).apply()

    var githubOwner: String
        get() = prefs.getString(KEY_GITHUB_OWNER, "") ?: ""
        set(value) = prefs.edit().putString(KEY_GITHUB_OWNER, value).apply()

    var activeModel: String
        get() = prefs.getString(KEY_ACTIVE_MODEL, DEFAULT_12_MODELS.first()) ?: DEFAULT_12_MODELS.first()
        set(value) = prefs.edit().putString(KEY_ACTIVE_MODEL, value).apply()

    var modelPriorityOrder: List<String>
        get() {
            val json = prefs.getString(KEY_MODEL_PRIORITY, null)
            return if (json.isNullOrEmpty()) {
                DEFAULT_12_MODELS
            } else {
                try {
                    val type = object : TypeToken<List<String>>() {}.type
                    val parsed: List<String>? = gson.fromJson(json, type)
                    if (parsed.isNullOrEmpty()) DEFAULT_12_MODELS else parsed
                } catch (_: Exception) {
                    DEFAULT_12_MODELS
                }
            }
        }
        set(value) {
            val json = gson.toJson(value)
            prefs.edit().putString(KEY_MODEL_PRIORITY, json).apply()
        }

    var autoFallback: Boolean
        get() = prefs.getBoolean(KEY_AUTO_FALLBACK, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_FALLBACK, value).apply()

    var autoFixCi: Boolean
        get() = prefs.getBoolean(KEY_AUTO_FIX_CI, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_FIX_CI, value).apply()

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTICS, value).apply()

    var timeoutSeconds: Int
        get() = prefs.getInt(KEY_TIMEOUT_MODE, 45)
        set(value) = prefs.edit().putInt(KEY_TIMEOUT_MODE, value).apply()

    var requestTimeoutMinutes: Int
        get() = prefs.getInt(KEY_REQUEST_TIMEOUT_MINUTES, DEFAULT_REQUEST_TIMEOUT_MINUTES)
            .coerceIn(MIN_REQUEST_TIMEOUT_MINUTES, MAX_REQUEST_TIMEOUT_MINUTES)
        set(value) {
            val clamped = value.coerceIn(MIN_REQUEST_TIMEOUT_MINUTES, MAX_REQUEST_TIMEOUT_MINUTES)
            prefs.edit().putInt(KEY_REQUEST_TIMEOUT_MINUTES, clamped).apply()
        }

    var startColorHex: Long
        get() = prefs.getLong(KEY_THEME_START_COLOR, 0xFFFF9100L)
        set(value) = prefs.edit().putLong(KEY_THEME_START_COLOR, value).apply()

    var endColorHex: Long
        get() = prefs.getLong(KEY_THEME_END_COLOR, 0xFFFF1744L)
        set(value) = prefs.edit().putLong(KEY_THEME_END_COLOR, value).apply()

    var colorIntensity: ColorIntensity
        get() {
            val name = prefs.getString(KEY_THEME_INTENSITY, ColorIntensity.HEAVY.name)
            return try {
                ColorIntensity.valueOf(name ?: ColorIntensity.HEAVY.name)
            } catch (_: Exception) {
                ColorIntensity.HEAVY
            }
        }
        set(value) = prefs.edit().putString(KEY_THEME_INTENSITY, value.name).apply()

    fun getSavedProjects(): List<ProjectItem> {
        val json = prefs.getString(KEY_PROJECTS, null)
        return if (json.isNullOrEmpty()) {
            emptyList()
        } else {
            try {
                val type = object : TypeToken<List<ProjectItem>>() {}.type
                gson.fromJson<List<ProjectItem>>(json, type) ?: emptyList()
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    fun saveProjects(projects: List<ProjectItem>) {
        prefs.edit().putString(KEY_PROJECTS, gson.toJson(projects)).apply()
    }
}
