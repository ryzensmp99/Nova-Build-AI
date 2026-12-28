package com.novabuild.ai.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.novabuild.ai.data.model.AppGameSubMode
import com.novabuild.ai.data.model.BuildCategory
import com.novabuild.ai.data.model.ColorIntensity
import com.novabuild.ai.data.model.GodotDimension
import com.novabuild.ai.data.model.LogEntry
import com.novabuild.ai.data.model.LogLevel
import com.novabuild.ai.data.model.ProjectItem
import com.novabuild.ai.data.preferences.PreferenceManager
import com.novabuild.ai.data.remote.BansosApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class NovaBuildViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferenceManager(application)
    private val apiService = BansosApiService(
        getBaseUrl = { prefs.baseUrl },
        getApiKey = { prefs.bansosApiKey },
        getTimeoutSeconds = { prefs.timeoutSeconds }
    )

    val startColor = mutableStateOf(Color(prefs.startColorHex))
    val endColor = mutableStateOf(Color(prefs.endColorHex))
    val colorIntensity = mutableStateOf(prefs.colorIntensity)

    val bansosApiKey = mutableStateOf(prefs.bansosApiKey)
    val baseUrl = mutableStateOf(prefs.baseUrl)
    val githubToken = mutableStateOf(prefs.githubToken)
    val githubOwner = mutableStateOf(prefs.githubOwner)
    val autoFallback = mutableStateOf(prefs.autoFallback)
    val autoFixCi = mutableStateOf(prefs.autoFixCi)
    val hapticsEnabled = mutableStateOf(prefs.hapticsEnabled)
    val timeoutSeconds = mutableStateOf(prefs.timeoutSeconds)

    val modelPriorityOrder = mutableStateListOf<String>().apply {
        addAll(prefs.modelPriorityOrder)
    }
    val activeModel = mutableStateOf(prefs.activeModel)

    val selectedCategory = mutableStateOf(BuildCategory.MINECRAFT_PLUGIN)
    val mcPluginSoftware = mutableStateOf("Paper")
    val mcModLoader = mutableStateOf("Fabric")
    val selectedJavaVersion = mutableStateOf("Java 21")
    val selectedMcVersion = mutableStateOf("1.21.4")
    val appGameSubMode = mutableStateOf(AppGameSubMode.ANDROID_APP)
    val godotDimension = mutableStateOf(GodotDimension.THREE_D)
    val godotGenre = mutableStateOf("Survival / RPG")
    val repoName = mutableStateOf("my-awesome-build")
    val promptInput = mutableStateOf("")
    val isBuilding = mutableStateOf(false)
    val buildProgress = mutableStateOf(0f)
    val currentBuildStep = mutableStateOf("Idle")
    val updatingProjectId = mutableStateOf<String?>(null)
    val updatingProjectName = mutableStateOf<String?>(null)

    val projectsList = mutableStateListOf<ProjectItem>().apply {
        addAll(prefs.getSavedProjects())
    }

    val liveLogs = mutableStateListOf<LogEntry>()
    val bansosTestStatus = mutableStateOf<String?>(null)
    val githubTestStatus = mutableStateOf<String?>(null)

    private var currentBuildJob: Job? = null

    init {
        addLog(LogLevel.INFO, "Nova Build AI Engine Initialized. Ready for bansos.gratis.")
    }

    fun addLog(level: LogLevel, message: String, model: String? = null) {
        liveLogs.add(0, LogEntry(level = level, message = message, model = model))
        if (liveLogs.size > 250) {
            liveLogs.removeAt(liveLogs.lastIndex)
        }
    }

    fun clearLogs() {
        liveLogs.clear()
        addLog(LogLevel.INFO, "Live console cleared.")
    }

    fun setTheme(start: Color, end: Color) {
        startColor.value = start
        endColor.value = end
        prefs.startColorHex = start.toArgb().toLong() and 0xFFFFFFFFL
        prefs.endColorHex = end.toArgb().toLong() and 0xFFFFFFFFL
    }

    fun setIntensity(intensity: ColorIntensity) {
        colorIntensity.value = intensity
        prefs.colorIntensity = intensity
    }

    fun saveCredentials(key: String, url: String, ghToken: String, ghOwner: String) {
        bansosApiKey.value = key.trim()
        baseUrl.value = url.trim()
        githubToken.value = ghToken.trim()
        githubOwner.value = ghOwner.trim()
        prefs.bansosApiKey = bansosApiKey.value
        prefs.baseUrl = baseUrl.value
        prefs.githubToken = githubToken.value
        prefs.githubOwner = githubOwner.value
        addLog(LogLevel.SUCCESS, "Credentials saved successfully.")
    }

    fun moveModelUp(index: Int) {
        if (index > 0 && index < modelPriorityOrder.size) {
            val item = modelPriorityOrder.removeAt(index)
            modelPriorityOrder.add(index - 1, item)
            prefs.modelPriorityOrder = modelPriorityOrder.toList()
            addLog(LogLevel.INFO, "Moved $item up to priority #${index}.", model = item)
        }
    }

    fun moveModelDown(index: Int) {
        if (index >= 0 && index < modelPriorityOrder.lastIndex) {
            val item = modelPriorityOrder.removeAt(index)
            modelPriorityOrder.add(index + 1, item)
            prefs.modelPriorityOrder = modelPriorityOrder.toList()
            addLog(LogLevel.INFO, "Moved $item down to priority #${index + 2}.", model = item)
        }
    }

    fun resetModelPriority() {
        modelPriorityOrder.clear()
        modelPriorityOrder.addAll(PreferenceManager.DEFAULT_12_MODELS)
        prefs.modelPriorityOrder = PreferenceManager.DEFAULT_12_MODELS
        selectActiveModel(PreferenceManager.DEFAULT_12_MODELS.first())
        addLog(LogLevel.INFO, "Model priority queue reset to Power -> Fast default (12 models).")
    }

    fun selectActiveModel(model: String) {
        activeModel.value = model
        prefs.activeModel = model
        addLog(LogLevel.INFO, "Active model set to $model", model = model)
    }

    fun toggleAutoFallback(enabled: Boolean) {
        autoFallback.value = enabled
        prefs.autoFallback = enabled
        addLog(LogLevel.INFO, "Auto/Smart Fallback ${if (enabled) "enabled" else "disabled"}.")
    }

    fun toggleAutoFixCi(enabled: Boolean) {
        autoFixCi.value = enabled
        prefs.autoFixCi = enabled
        addLog(LogLevel.INFO, "Auto-Fix CI ${if (enabled) "enabled" else "disabled"}.")
    }

    fun toggleHaptics(enabled: Boolean) {
        hapticsEnabled.value = enabled
        prefs.hapticsEnabled = enabled
    }

    fun setTimeoutSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(15, 120)
        timeoutSeconds.value = clamped
        prefs.timeoutSeconds = clamped
        addLog(LogLevel.INFO, "API timeout updated to ${clamped}s.")
    }

    fun testBansosConnection() {
        if (bansosApiKey.value.isBlank()) {
            bansosTestStatus.value = "Error: Enter your bansos.gratis API key first."
            addLog(LogLevel.ERROR, "Bansos connection test aborted: missing API key.")
            return
        }
        bansosTestStatus.value = "Testing connection to ${baseUrl.value}..."
        addLog(LogLevel.INFO, "Testing bansos.gratis /models endpoint...")
        viewModelScope.launch {
            val result = apiService.fetchModels()
            result.onSuccess { models ->
                val msg = "Connected! ${models.size} live models reported."
                bansosTestStatus.value = msg
                addLog(LogLevel.SUCCESS, msg)
            }.onFailure { err ->
                val msg = "Failed: ${err.message ?: "Unknown error"}"
                bansosTestStatus.value = msg
                addLog(LogLevel.ERROR, "Bansos test failed: ${err.message}")
            }
        }
    }

    fun testGithubConnection() {
        val token = githubToken.value.trim()
        if (token.isEmpty()) {
            githubTestStatus.value = "Error: Enter a GitHub PAT first."
            addLog(LogLevel.ERROR, "GitHub connection test aborted: missing token.")
            return
        }
        githubTestStatus.value = "Verifying GitHub token..."
        addLog(LogLevel.INFO, "Checking GitHub API /user credentials...")
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    val client = OkHttpClient.Builder()
                        .connectTimeout(15, TimeUnit.SECONDS)
                        .readTimeout(15, TimeUnit.SECONDS)
                        .build()
                    val req = Request.Builder()
                        .url("https://api.github.com/user")
                        .header("Authorization", "Bearer $token")
                        .header("Accept", "application/vnd.github+json")
                        .get()
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            Result.success("GitHub token verified (HTTP ${resp.code}).")
                        } else {
                            Result.failure(Exception("HTTP ${resp.code}: ${resp.message}"))
                        }
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
            result.onSuccess { msg ->
                githubTestStatus.value = msg
                addLog(LogLevel.SUCCESS, msg)
            }.onFailure { err ->
                val msg = "Failed: ${err.message ?: "Unknown error"}"
                githubTestStatus.value = msg
                addLog(LogLevel.ERROR, "GitHub test failed: ${err.message}")
            }
        }
    }

    fun syncModelsFromBansos() {
        testBansosConnection()
    }

    fun loadProjectForUpdate(project: ProjectItem) {
        updatingProjectId.value = project.id
        updatingProjectName.value = project.name
        selectedCategory.value = project.category
        repoName.value = project.repoName
        promptInput.value = project.prompt
        selectedJavaVersion.value = project.javaVersion
        selectedMcVersion.value = project.mcVersion
        when (project.category) {
            BuildCategory.MINECRAFT_PLUGIN -> mcPluginSoftware.value = project.targetSoftware
            BuildCategory.MINECRAFT_MOD -> mcModLoader.value = project.targetSoftware
            BuildCategory.APP_GAME -> {
                appGameSubMode.value = if (project.targetSoftware.contains("Godot", ignoreCase = true)) {
                    AppGameSubMode.GODOT_GAME
                } else {
                    AppGameSubMode.ANDROID_APP
                }
            }
            BuildCategory.PANEL_SCRIPT -> Unit
            BuildCategory.MINE_LAUNCHER -> Unit
        }
        addLog(LogLevel.INFO, "Loaded '${project.name}' into Build Studio (Update Mode).")
    }

    fun cancelUpdateMode() {
        updatingProjectId.value = null
        updatingProjectName.value = null
        addLog(LogLevel.INFO, "Exited Update Mode.")
    }

    fun deleteProject(projectId: String) {
        val target = projectsList.find { it.id == projectId }
        projectsList.removeAll { it.id == projectId }
        prefs.saveProjects(projectsList.toList())
        if (updatingProjectId.value == projectId) {
            updatingProjectId.value = null
            updatingProjectName.value = null
        }
        addLog(LogLevel.WARNING, "Deleted project '${target?.name ?: projectId}'.")
    }

    fun stopBuild() {
        currentBuildJob?.cancel()
        currentBuildJob = null
        isBuilding.value = false
        currentBuildStep.value = "Cancelled"
        buildProgress.value = 0f
        addLog(LogLevel.WARNING, "Build pipeline stopped by user.")
    }

    fun startBuild() {
        if (isBuilding.value) return
        val prompt = promptInput.value.trim()
        if (prompt.isEmpty()) {
            addLog(LogLevel.WARNING, "Enter a build prompt before starting.")
            return
        }

        val category = selectedCategory.value
        val targetSoftware = when (category) {
            BuildCategory.MINECRAFT_PLUGIN -> mcPluginSoftware.value
            BuildCategory.MINECRAFT_MOD -> mcModLoader.value
            BuildCategory.APP_GAME -> {
                if (appGameSubMode.value == AppGameSubMode.ANDROID_APP) {
                    "Android App (Compose)"
                } else {
                    val dimLabel = if (godotDimension.value == GodotDimension.TWO_D) "2D" else "3D"
                    "Godot 4 $dimLabel (${godotGenre.value})"
                }
            }
            BuildCategory.PANEL_SCRIPT -> "MinxPanel / install.sh"
            BuildCategory.MINE_LAUNCHER -> "Minex Edition Launcher"
        }

        val cleanRepo = repoName.value.trim().ifEmpty { "nova-build-project" }
        val isUpdate = updatingProjectId.value != null
        val targetUpdateId = updatingProjectId.value

        currentBuildJob = viewModelScope.launch {
            isBuilding.value = true
            buildProgress.value = 0.08f
            currentBuildStep.value = if (isUpdate) "Preparing update blueprint..." else "Initializing Nova Build pipeline..."
            val sessionLogs = mutableListOf<String>()

            fun record(level: LogLevel, msg: String, model: String? = null) {
                addLog(level, msg, model)
                val tag = if (model != null) "[$level][$model]" else "[$level]"
                sessionLogs.add("$tag $msg")
            }

            record(
                LogLevel.INFO,
                "${if (isUpdate) "Updating" else "Building"} '$cleanRepo' ($targetSoftware | ${selectedJavaVersion.value} | ${selectedMcVersion.value})"
            )

            val orderedCandidates = buildList {
                add(activeModel.value)
                if (autoFallback.value) {
                    modelPriorityOrder.forEach { m ->
                        if (!contains(m)) add(m)
                    }
                }
            }

            val systemPrompt = "You are Nova Build AI, an expert autonomous software architect. " +
                "Produce a concise build plan and file manifest for: ${category.label} ($targetSoftware). " +
                "Target Java: ${selectedJavaVersion.value}, Version: ${selectedMcVersion.value}."

            var generatedSummary = ""
            var usedModel = activeModel.value
            var succeeded = false

            if (bansosApiKey.value.isBlank()) {
                buildProgress.value = 0.45f
                currentBuildStep.value = "No API key set — generating offline blueprint..."
                record(LogLevel.WARNING, "No bansos.gratis API key configured. Generating local blueprint summary.")
                delay(450)
                generatedSummary = "Offline Blueprint for $cleanRepo\n" +
                    "Category: ${category.label}\n" +
                    "Target: $targetSoftware\n" +
                    "Java: ${selectedJavaVersion.value} | Version: ${selectedMcVersion.value}\n" +
                    "Prompt: $prompt\n\n" +
                    "Add your bansos.gratis API key in Settings for live AI code generation."
                succeeded = true
            } else {
                for ((idx, candidate) in orderedCandidates.withIndex()) {
                    usedModel = candidate
                    if (idx > 0) {
                        record(LogLevel.AI_SWITCH, "Smart Fallback switching to $candidate", model = candidate)
                    }
                    buildProgress.value = (0.15f + (idx * 0.06f)).coerceAtMost(0.75f)
                    currentBuildStep.value = "Generating with $candidate..."
                    record(LogLevel.INFO, "Requesting completion from $candidate...", model = candidate)

                    val result = apiService.createChatCompletion(
                        model = candidate,
                        systemPrompt = systemPrompt,
                        userPrompt = prompt
                    )
                    if (result.isSuccess) {
                        generatedSummary = result.getOrNull().orEmpty().ifBlank {
                            "Model $candidate completed with an empty response."
                        }
                        if (activeModel.value != candidate) {
                            activeModel.value = candidate
                            prefs.activeModel = candidate
                        }
                        record(LogLevel.SUCCESS, "Generation completed by $candidate.", model = candidate)
                        succeeded = true
                        break
                    } else {
                        val errMsg = result.exceptionOrNull()?.message ?: "Unknown error"
                        record(LogLevel.ERROR, "Model $candidate failed: $errMsg", model = candidate)
                        if (!autoFallback.value) break
                    }
                }
            }

            buildProgress.value = 0.9f
            currentBuildStep.value = if (succeeded) "Saving project artifact..." else "Build failed"
            delay(200)

            val now = System.currentTimeMillis()
            if (isUpdate && targetUpdateId != null) {
                val existingIndex = projectsList.indexOfFirst { it.id == targetUpdateId }
                if (existingIndex >= 0) {
                    val existing = projectsList[existingIndex]
                    projectsList[existingIndex] = existing.copy(
                        name = cleanRepo,
                        category = category,
                        targetSoftware = targetSoftware,
                        javaVersion = selectedJavaVersion.value,
                        mcVersion = selectedMcVersion.value,
                        repoName = cleanRepo,
                        prompt = prompt,
                        status = if (succeeded) "Updated" else "Failed",
                        lastUpdated = now,
                        logs = sessionLogs.toList(),
                        generatedFilesSummary = if (succeeded) generatedSummary else "Update failed. See logs for details."
                    )
                }
                updatingProjectId.value = null
                updatingProjectName.value = null
            } else {
                val newItem = ProjectItem(
                    name = cleanRepo,
                    category = category,
                    targetSoftware = targetSoftware,
                    javaVersion = selectedJavaVersion.value,
                    mcVersion = selectedMcVersion.value,
                    repoName = cleanRepo,
                    prompt = prompt,
                    status = if (succeeded) "Completed" else "Failed",
                    lastUpdated = now,
                    logs = sessionLogs.toList(),
                    generatedFilesSummary = if (succeeded) generatedSummary else "Build failed. See logs for details."
                )
                projectsList.add(0, newItem)
            }

            prefs.saveProjects(projectsList.toList())

            buildProgress.value = 1f
            currentBuildStep.value = if (succeeded) "Completed ($usedModel)" else "Failed — check Live Console"
            isBuilding.value = false
            if (succeeded) {
                record(LogLevel.SUCCESS, "Build finished successfully for '$cleanRepo'.", model = usedModel)
            } else {
                record(LogLevel.ERROR, "All candidate models failed for '$cleanRepo'.")
            }
        }
    }
}
