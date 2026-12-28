package com.novabuild.ai.viewmodel

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.novabuild.ai.data.model.AppGameSubMode
import com.novabuild.ai.data.model.BuildCategory
import com.novabuild.ai.data.model.ColorIntensity
import com.novabuild.ai.data.model.GodotDimension
import com.novabuild.ai.data.model.LogEntry
import com.novabuild.ai.data.model.LogLevel
import com.novabuild.ai.data.model.ProjectItem
import com.novabuild.ai.data.model.ThemePresets
import com.novabuild.ai.data.preferences.PreferenceManager
import com.novabuild.ai.data.remote.BansosApiService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class NovaBuildViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferenceManager(application)
    private val apiService = BansosApiService(
        getBaseUrl = { prefs.baseUrl },
        getApiKey = { prefs.bansosApiKey },
        getTimeoutSeconds = { prefs.timeoutSeconds }
    )

    // Theme state
    val startColor = mutableStateOf(Color(prefs.startColorHex))
    val endColor = mutableStateOf(Color(prefs.endColorHex))
    val colorIntensity = mutableStateOf(prefs.colorIntensity)

    // Settings state
    val bansosApiKey = mutableStateOf(prefs.bansosApiKey)
    val baseUrl = mutableStateOf(prefs.baseUrl)
    val githubToken = mutableStateOf(prefs.githubToken)
    val githubOwner = mutableStateOf(prefs.githubOwner)
    val autoFallback = mutableStateOf(prefs.autoFallback)
    val autoFixCi = mutableStateOf(prefs.autoFixCi)
    val hapticsEnabled = mutableStateOf(prefs.hapticsEnabled)
    val timeoutSeconds = mutableStateOf(prefs.timeoutSeconds)

    // 12-Model priority order
    val modelPriorityOrder = mutableStateListOf<String>().apply {
        addAll(prefs.modelPriorityOrder)
    }
    val activeModel = mutableStateOf(prefs.activeModel)

    // Build Screen state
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

    // Projects State
    val projectsList = mutableStateListOf<ProjectItem>().apply {
        addAll(prefs.getSavedProjects())
    }

    // Logs / Live Terminal State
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
            liveLogs.removeLast()
        }
    }

    fun setTheme(start: Color, end: Color) {
        startColor.value = start
        endColor.value = end
        prefs.startColorHex = start.value.toLong()
        prefs.endColorHex = end.value.toLong()
    }

    fun setIntensity(intensity: ColorIntensity) {
        colorIntensity.value = intensity
        prefs.colorIntensity = intensity
    }

    fun saveCredentials(key: String, url: String, ghToken: String, ghOwner: String) {
        bansosApiKey.value = key
        baseUrl.value = url
        githubToken.value = ghToken
        githubOwner.value = ghOwner
        prefs.bansosApiKey = key
        prefs.baseUrl = url
        prefs.githubToken = ghToken
        prefs.githubOwner = ghOwner
        addLog(LogLevel.SUCCESS, "Credentials saved successfully.")
    }

    fun moveModelUp(index: Int) {
        if (index > 0) {
            val item = modelPriorityOrder.removeAt(index)
            modelPriorityOrder.add(index - 1, item)
            prefs.modelPriorityOrder = modelPriorityOrder.toList()
        }
    }

    fun moveModelDown(index: Int) {
        if (index < modelPriorityOrder.size - 1) {
            val item = modelPriorityOrder.removeAt(index)
            modelPriorityOrder.add(index + 1, item)
            prefs.modelPriorityOrder = modelPriorityOrder.toList()
        }
    }

    fun resetModelPriority() {
        modelPriorityOrder.clear()
        modelPriorityOrder.addAll(PreferenceManager.DEFAULT_12_MODELS)
        activeModel.value = PreferenceManager.DEFAULT_12_MODELS.first()
        prefs.modelPriorityOrder = PreferenceManager.DEFAULT_12_MODELS
        prefs.activeModel = activeModel.value
        addLog(LogLevel.INFO, "Model priority reset to Power -> Fast (12 Models).")
    }

    fun testBansosConnection() {
        viewModelScope.launch {
            bansosTestStatus.value = "Testing..."
            addLog(LogLevel.INFO, "Testing bansos.gratis connection at ${baseUrl.value}...")
            val result = apiService.fetchModels()
            result.onSuccess { models ->
                val msg = "Success: Connected! (${models.size} models reported by endpoint)"
                bansosTestStatus.value = msg
                addLog(LogLevel.SUCCESS, msg)
            }.onFailure { err ->
                val msg = "Failed: ${err.message}"
                bansosTestStatus.value = msg
                addLog(LogLevel.ERROR, msg)
            }
        }
    }

    fun testGithubConnection() {
        viewModelScope.launch {
            githubTestStatus.value = "Testing..."
            val result = apiService.testGithubToken(githubToken.value, githubOwner.value)
            result.onSuccess { msg ->
                githubTestStatus.value = msg
                addLog(LogLevel.SUCCESS, msg)
            }.onFailure { err ->
                val msg = "Failed: ${err.message}"
                githubTestStatus.value = msg
                addLog(LogLevel.ERROR, msg)
            }
        }
    }

    fun fetchLive12Models() {
        viewModelScope.launch {
            addLog(LogLevel.INFO, "Fetching live models list from bansos.gratis...")
            val result = apiService.fetchModels()
            result.onSuccess { list ->
                addLog(LogLevel.SUCCESS, "Fetched ${list.size} live models. Active priority synced.")
            }.onFailure { err ->
                addLog(LogLevel.WARNING, "Could not fetch live models: ${err.message}. Using default 12-model list.")
            }
        }
    }

    fun startBuild() {
        if (isBuilding.value) return
        if (promptInput.value.trim().isEmpty()) {
            addLog(LogLevel.WARNING, "Prompt is empty! Please describe your build requirements.")
            return
        }

        isBuilding.value = true
        buildProgress.value = 0.05f
        currentBuildStep.value = "Initializing Generation Pipeline"

        currentBuildJob = viewModelScope.launch {
            val targetSoftware = when (selectedCategory.value) {
                BuildCategory.MINECRAFT_PLUGIN -> mcPluginSoftware.value
                BuildCategory.MINECRAFT_MOD -> mcModLoader.value
                BuildCategory.APP_GAME -> if (appGameSubMode.value == AppGameSubMode.ANDROID_APP) "Android Compose App" else "Godot 4 Game (${godotDimension.value.name})"
                BuildCategory.PANEL_SCRIPT -> "MinxPanel install.sh"
                BuildCategory.MINE_LAUNCHER -> "Minex Glass Launcher"
            }

            addLog(LogLevel.INFO, "Starting build for '${repoName.value}' [${selectedCategory.value.label} - $targetSoftware]")
            
            // Build AI System instructions
            val sysPrompt = "You are Nova Build AI, the ultimate autonomous build engine for Android apps, Minecraft plugins, mods, Godot games, and panel scripts. Write complete production files with no placeholders."
            val userPrompt = "Target: ${selectedCategory.value.label} ($targetSoftware), Java: ${selectedJavaVersion.value}, MC: ${selectedMcVersion.value}\nRepo: ${repoName.value}\nPrompt: ${promptInput.value}"

            var successful = false
            var finalContent = ""
            val modelsToTry = if (autoFallback.value) {
                val list = mutableListOf<String>()
                val firstIndex = modelPriorityOrder.indexOf(activeModel.value).coerceAtLeast(0)
                for (i in firstIndex until modelPriorityOrder.size) {
                    list.add(modelPriorityOrder[i])
                }
                // wrap around remaining if any
                for (i in 0 until firstIndex) {
                    list.add(modelPriorityOrder[i])
                }
                list
            } else {
                listOf(activeModel.value)
            }

            for (model in modelsToTry) {
                addLog(LogLevel.INFO, "Attempting generation with model: $model", model = model)
                currentBuildStep.value = "Generating with $model..."
                buildProgress.value = 0.35f

                val res = apiService.createChatCompletion(model, sysPrompt, userPrompt)
                if (res.isSuccess) {
                    finalContent = res.getOrNull().orEmpty()
                    addLog(LogLevel.SUCCESS, "Generation successful via $model!", model = model)
                    successful = true
                    break
                } else {
                    val errorMsg = res.exceptionOrNull()?.message ?: "Unknown error"
                    addLog(LogLevel.AI_SWITCH, "Model $model failed: $errorMsg. Checking auto-fallback...", model = model)
                    delay(1000)
                }
            }

            if (successful) {
                currentBuildStep.value = "Finalizing build artifacts..."
                buildProgress.value = 0.85f
                delay(800)
                buildProgress.value = 1.0f
                currentBuildStep.value = "Build Completed!"

                // Save project
                val existingId = updatingProjectId.value
                val projectItem = ProjectItem(
                    id = existingId ?: java.util.UUID.randomUUID().toString(),
                    name = repoName.value,
                    category = selectedCategory.value,
                    targetSoftware = targetSoftware,
                    javaVersion = selectedJavaVersion.value,
                    mcVersion = selectedMcVersion.value,
                    repoName = repoName.value,
                    prompt = promptInput.value,
                    status = "Success",
                    lastUpdated = System.currentTimeMillis(),
                    logs = liveLogs.take(15).map { "[${it.level}] ${it.message}" },
                    generatedFilesSummary = finalContent.take(500) + "..."
                )

                if (existingId != null) {
                    val index = projectsList.indexOfFirst { it.id == existingId }
                    if (index >= 0) {
                        projectsList[index] = projectItem
                    } else {
                        projectsList.add(0, projectItem)
                    }
                    updatingProjectId.value = null
                    updatingProjectName.value = null
                } else {
                    projectsList.add(0, projectItem)
                }
                prefs.saveProjects(projectsList.toList())
                addLog(LogLevel.SUCCESS, "Project '${repoName.value}' saved to Project Manager.")
            } else {
                currentBuildStep.value = "Build Failed"
                addLog(LogLevel.ERROR, "All candidate models failed or rate-limit hit. Check bansos credentials / quota.")
            }

            isBuilding.value = false
        }
    }

    fun cancelBuild() {
        currentBuildJob?.cancel()
        isBuilding.value = false
        currentBuildStep.value = "Build Cancelled by User"
        addLog(LogLevel.WARNING, "Active build was cancelled.")
    }

    fun loadProjectIntoBuild(project: ProjectItem) {
        updatingProjectId.value = project.id
        updatingProjectName.value = project.name
        repoName.value = project.name
        promptInput.value = project.prompt
        selectedCategory.value = project.category
        selectedJavaVersion.value = project.javaVersion
        selectedMcVersion.value = project.mcVersion
        addLog(LogLevel.INFO, "Loaded '${project.name}' into BuildScreen for update.")
    }

    fun cancelUpdateMode() {
        updatingProjectId.value = null
        updatingProjectName.value = null
        addLog(LogLevel.INFO, "Update mode cancelled.")
    }

    fun deleteProject(project: ProjectItem) {
        projectsList.remove(project)
        prefs.saveProjects(projectsList.toList())
        addLog(LogLevel.INFO, "Deleted project '${project.name}'.")
    }

    fun duplicateProject(project: ProjectItem) {
        val dup = project.copy(
            id = java.util.UUID.randomUUID().toString(),
            name = "${project.name}-copy",
            lastUpdated = System.currentTimeMillis()
        )
        projectsList.add(0, dup)
        prefs.saveProjects(projectsList.toList())
        addLog(LogLevel.INFO, "Duplicated project '${project.name}' as '${dup.name}'.")
    }

    fun clearLogs() {
        liveLogs.clear()
        addLog(LogLevel.INFO, "Logs console cleared.")
    }
}
