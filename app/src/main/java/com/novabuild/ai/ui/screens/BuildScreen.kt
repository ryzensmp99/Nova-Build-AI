package com.novabuild.ai.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novabuild.ai.data.model.AppGameSubMode
import com.novabuild.ai.data.model.BuildCategory
import com.novabuild.ai.data.model.GodotDimension
import com.novabuild.ai.data.model.LogLevel
import com.novabuild.ai.data.model.ProjectItem
import com.novabuild.ai.data.preferences.PreferenceManager
import com.novabuild.ai.data.remote.BansosApiService
import com.novabuild.ai.ui.components.GlassCard
import com.novabuild.ai.ui.components.GlowGradientButton
import com.novabuild.ai.ui.theme.NovaAmber
import com.novabuild.ai.ui.theme.NovaDarkBg
import com.novabuild.ai.ui.theme.NovaGreen
import com.novabuild.ai.ui.theme.NovaRed
import com.novabuild.ai.ui.theme.NovaTextDim
import com.novabuild.ai.ui.theme.NovaTextWhite
import com.novabuild.ai.viewmodel.NovaBuildViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private data class CategoryDisplayMeta(
    val category: BuildCategory,
    val title: String,
    val description: String,
    val icon: ImageVector
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BuildScreen(viewModel: NovaBuildViewModel) {
    val context = LocalContext.current
    val prefs = remember(context) { PreferenceManager(context) }
    val scope = rememberCoroutineScope()
    var activeBuildJob by remember { mutableStateOf<Job?>(null) }

    val apiService = remember(prefs) {
        BansosApiService(
            getBaseUrl = { prefs.baseUrl },
            getApiKey = { prefs.bansosApiKey },
            getTimeoutSeconds = { prefs.timeoutSeconds },
            getTimeoutMinutes = { prefs.requestTimeoutMinutes }
        )
    }

    val startColor = viewModel.startColor.value
    val endColor = viewModel.endColor.value
    val intensity = viewModel.colorIntensity.value

    val scrollState = rememberScrollState()

    var showModelSheet by remember { mutableStateOf(false) }
    var showCategorySheet by remember { mutableStateOf(false) }
    var showJavaSheet by remember { mutableStateOf(false) }
    var showMcVersionSheet by remember { mutableStateOf(false) }

    val modelsList = remember(viewModel.modelPriorityOrder.toList()) {
        val current = viewModel.modelPriorityOrder.toList()
        if (current.isEmpty()) PreferenceManager.DEFAULT_12_MODELS else current
    }

    val categoryMetas = remember {
        listOf(
            CategoryDisplayMeta(
                category = BuildCategory.MINECRAFT_PLUGIN,
                title = "Minecraft Plugin",
                description = "Paper, Spigot, Purpur with multi-Java version target",
                icon = Icons.Default.Extension
            ),
            CategoryDisplayMeta(
                category = BuildCategory.MINECRAFT_MOD,
                title = "Minecraft Mod",
                description = "Fabric, NeoForge, Forge, Quilt mod builder",
                icon = Icons.Default.Memory
            ),
            CategoryDisplayMeta(
                category = BuildCategory.APP_GAME,
                title = "Android App / Game (Godot Engine 4)",
                description = "Native Compose Apps & Godot 4 2D/3D Games",
                icon = Icons.Default.Games
            ),
            CategoryDisplayMeta(
                category = BuildCategory.PANEL_SCRIPT,
                title = "Panel / Script (install.sh)",
                description = "MinxPanel, install.sh & server automation configs",
                icon = Icons.Default.Terminal
            ),
            CategoryDisplayMeta(
                category = BuildCategory.MINE_LAUNCHER,
                title = "Minex Edition Launcher",
                description = "Futuristic Minecraft Android Glass Launcher Edition",
                icon = Icons.Default.RocketLaunch
            )
        )
    }

    val javaVersionsMap = remember {
        linkedMapOf(
            "Java 25" to listOf("26.3", "26.2", "26.1.2", "26.1"),
            "Java 21" to listOf(
                "1.21.11", "1.21.10", "1.21.9", "1.21.8", "1.21.7",
                "1.21.6", "1.21.5", "1.21.4", "1.21.3", "1.21.2", "1.21.1", "1.21"
            ),
            "Java 17" to listOf(
                "1.20.6", "1.20.5", "1.20.4", "1.20.3", "1.20.2", "1.20.1", "1.20",
                "1.19.4", "1.19.3", "1.19.2", "1.19.1", "1.19",
                "1.18.2", "1.18.1", "1.18", "1.17.1", "1.17"
            ),
            "Java 27" to listOf("26.3", "26.2", "26.1.2", "26.1")
        )
    }

    val javaDescriptions = remember {
        mapOf(
            "Java 25" to "Next-gen runtime (MC 26.x)",
            "Java 21" to "Recommended LTS (MC 1.21.x)",
            "Java 17" to "Legacy LTS (MC 1.17 – 1.20.6)",
            "Java 27" to "Experimental runtime (MC 26.x)"
        )
    }

    LaunchedEffect(viewModel.selectedJavaVersion.value) {
        val validVersions = javaVersionsMap[viewModel.selectedJavaVersion.value]
        if (validVersions == null) {
            viewModel.selectedJavaVersion.value = "Java 21"
            viewModel.selectedMcVersion.value = "1.21.4"
        } else if (viewModel.selectedMcVersion.value !in validVersions) {
            viewModel.selectedMcVersion.value = validVersions.first()
        }
    }

    val activeModelIndex = modelsList.indexOf(viewModel.activeModel.value).let { idx ->
        if (idx >= 0) idx + 1 else 1
    }
    val activeModelLabel = "$activeModelIndex. ${viewModel.activeModel.value}"
    val activeCategoryMeta = categoryMetas.firstOrNull { it.category == viewModel.selectedCategory.value }
        ?: categoryMetas.first()
    val mcVersionsForJava = javaVersionsMap[viewModel.selectedJavaVersion.value]
        ?: javaVersionsMap["Java 21"]!!

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = startColor,
        unfocusedBorderColor = Color(0x33FFFFFF),
        focusedTextColor = NovaTextWhite,
        unfocusedTextColor = NovaTextWhite,
        focusedLabelColor = startColor,
        unfocusedLabelColor = NovaTextDim,
        cursorColor = startColor,
        focusedContainerColor = Color(0x220B101D),
        unfocusedContainerColor = Color(0x220B101D)
    )

    val pluginSoftwares = listOf("Paper", "Spigot", "Purpur")
    val modLoaders = listOf("Fabric", "NeoForge", "Forge", "Quilt")
    val godotGenres = listOf("Survival / RPG", "Platformer", "FPS / Shooter", "Racing", "Puzzle")

    fun startBuildExecution() {
        val cleanRepo = viewModel.repoName.value.trim()
        val cleanPrompt = viewModel.promptInput.value.trim()
        if (cleanRepo.isEmpty()) {
            Toast.makeText(context, "Please enter a repository/project name", Toast.LENGTH_SHORT).show()
            return
        }
        if (cleanPrompt.isEmpty()) {
            Toast.makeText(context, "Please describe what you want to build", Toast.LENGTH_SHORT).show()
            return
        }
        if (prefs.bansosApiKey.isBlank()) {
            Toast.makeText(context, "Add your Bansos API key in Settings first", Toast.LENGTH_LONG).show()
            viewModel.addLog(LogLevel.ERROR, "Build aborted: Bansos API key is missing in Settings.")
            return
        }

        activeBuildJob?.cancel()
        activeBuildJob = scope.launch {
            viewModel.isBuilding.value = true
            viewModel.buildProgress.value = 0.08f
            val activeTimeout = prefs.requestTimeoutMinutes
            val runLogs = mutableListOf<String>()
            fun logStep(level: LogLevel, msg: String, model: String? = null) {
                viewModel.addLog(level, msg, model)
                runLogs.add("[${level.name}] $msg")
            }

            val targetSoftware = when (viewModel.selectedCategory.value) {
                BuildCategory.MINECRAFT_PLUGIN -> viewModel.mcPluginSoftware.value
                BuildCategory.MINECRAFT_MOD -> viewModel.mcModLoader.value
                BuildCategory.APP_GAME -> {
                    if (viewModel.appGameSubMode.value == AppGameSubMode.ANDROID_APP) {
                        "Android App (Compose)"
                    } else {
                        val dim = if (viewModel.godotDimension.value == GodotDimension.TWO_D) "2D" else "3D"
                        "Godot 4 ($dim - ${viewModel.godotGenre.value})"
                    }
                }
                BuildCategory.PANEL_SCRIPT -> "Panel / Script (install.sh)"
                BuildCategory.MINE_LAUNCHER -> "Minex Edition Launcher"
            }

            val javaUsed = if (
                viewModel.selectedCategory.value == BuildCategory.MINECRAFT_PLUGIN ||
                viewModel.selectedCategory.value == BuildCategory.MINECRAFT_MOD
            ) {
                viewModel.selectedJavaVersion.value
            } else {
                "N/A"
            }

            val mcUsed = if (
                viewModel.selectedCategory.value == BuildCategory.MINECRAFT_PLUGIN ||
                viewModel.selectedCategory.value == BuildCategory.MINECRAFT_MOD
            ) {
                viewModel.selectedMcVersion.value
            } else {
                "N/A"
            }

            val orderedModels = buildList {
                val primary = viewModel.activeModel.value
                add(primary)
                if (viewModel.autoFallback.value) {
                    modelsList.filterNot { it == primary }.forEach { add(it) }
                }
            }

            try {
                viewModel.currentBuildStep.value = "Preparing workspace (timeout: ${activeTimeout}m)..."
                logStep(
                    LogLevel.INFO,
                    "Starting build '$cleanRepo' • ${activeCategoryMeta.title} • Timeout: ${activeTimeout} min"
                )
                viewModel.buildProgress.value = 0.2f

                val systemPrompt = buildString {
                    append("You are Nova Build AI, an expert autonomous software architect. ")
                    append("Generate a concise, structured project plan and complete core source code for ")
                    append("${activeCategoryMeta.title} targeting $targetSoftware.")
                    if (javaUsed != "N/A") append(" Java version: $javaUsed. Minecraft version: $mcUsed.")
                    append(" Return clean, production-ready code with file paths.")
                }

                var responseText: String? = null
                var usedModel = orderedModels.first()
                var lastError: String? = null

                for ((index, model) in orderedModels.withIndex()) {
                    viewModel.currentBuildStep.value = "Generating with $model..."
                    viewModel.buildProgress.value = (0.3f + (index * 0.05f)).coerceAtMost(0.8f)
                    if (index > 0) {
                        logStep(LogLevel.AI_SWITCH, "Falling back to model: $model", model)
                        viewModel.activeModel.value = model
                        prefs.activeModel = model
                    } else {
                        logStep(LogLevel.INFO, "Sending request to $model (read/write timeout ${activeTimeout}m)", model)
                    }

                    val result = apiService.createChatCompletion(
                        model = model,
                        systemPrompt = systemPrompt,
                        userPrompt = cleanPrompt
                    )
                    if (result.isSuccess) {
                        responseText = result.getOrNull()
                        usedModel = model
                        break
                    } else {
                        lastError = result.exceptionOrNull()?.message ?: "Unknown error"
                        logStep(LogLevel.WARNING, "Model $model failed: $lastError", model)
                    }
                }

                if (responseText != null) {
                    viewModel.buildProgress.value = 0.92f
                    viewModel.currentBuildStep.value = "Saving build artifacts..."
                    val updatingId = viewModel.updatingProjectId.value
                    val projectItem = ProjectItem(
                        id = updatingId ?: java.util.UUID.randomUUID().toString(),
                        name = cleanRepo,
                        category = viewModel.selectedCategory.value,
                        targetSoftware = targetSoftware,
                        javaVersion = javaUsed,
                        mcVersion = mcUsed,
                        repoName = cleanRepo,
                        prompt = cleanPrompt,
                        status = "Completed",
                        lastUpdated = System.currentTimeMillis(),
                        logs = runLogs.toList(),
                        generatedFilesSummary = responseText.take(6000)
                    )

                    if (updatingId != null) {
                        val existingIdx = viewModel.projectsList.indexOfFirst { it.id == updatingId }
                        if (existingIdx >= 0) {
                            viewModel.projectsList[existingIdx] = projectItem
                        } else {
                            viewModel.projectsList.add(0, projectItem)
                        }
                        viewModel.updatingProjectId.value = null
                        viewModel.updatingProjectName.value = null
                    } else {
                        viewModel.projectsList.add(0, projectItem)
                    }
                    prefs.saveProjects(viewModel.projectsList.toList())

                    viewModel.buildProgress.value = 1f
                    viewModel.currentBuildStep.value = "Completed with $usedModel"
                    logStep(LogLevel.SUCCESS, "Build '$cleanRepo' completed successfully using $usedModel!", usedModel)
                    Toast.makeText(context, "Build completed with $usedModel!", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.currentBuildStep.value = "Build failed"
                    logStep(LogLevel.ERROR, "All attempted models failed. Last error: $lastError")
                    Toast.makeText(context, "Build failed: ${lastError ?: "Unknown error"}", Toast.LENGTH_LONG).show()
                }
            } catch (_: CancellationException) {
                viewModel.currentBuildStep.value = "Cancelled"
                logStep(LogLevel.WARNING, "Build cancelled by user.")
            } catch (e: Exception) {
                viewModel.currentBuildStep.value = "Error: ${e.message}"
                logStep(LogLevel.ERROR, "Unexpected build error: ${e.message}")
            } finally {
                viewModel.isBuilding.value = false
                activeBuildJob = null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBg)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Nova Build Studio",
                    color = NovaTextWhite,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "AI Multi-Engine Project Builder",
                    color = NovaTextDim,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(startColor.copy(alpha = 0.22f), endColor.copy(alpha = 0.22f))
                        )
                    )
                    .border(
                        BorderStroke(1.dp, startColor.copy(alpha = 0.45f)),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${prefs.requestTimeoutMinutes}m Timeout",
                    color = startColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (viewModel.updatingProjectId.value != null) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                startColor = NovaAmber,
                endColor = endColor,
                intensity = intensity
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = NovaAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Update Mode Active",
                            color = NovaAmber,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = viewModel.updatingProjectName.value ?: "Existing Project",
                            color = NovaTextWhite,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            viewModel.updatingProjectId.value = null
                            viewModel.updatingProjectName.value = null
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Exit update mode",
                            tint = NovaTextWhite
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            startColor = startColor,
            endColor = endColor,
            intensity = intensity
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = startColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Model Engine",
                            color = NovaTextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Fallback",
                            color = NovaTextDim,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = viewModel.autoFallback.value,
                            onCheckedChange = { enabled ->
                                viewModel.autoFallback.value = enabled
                                prefs.autoFallback = enabled
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = startColor,
                                uncheckedThumbColor = NovaTextDim,
                                uncheckedTrackColor = Color(0x33FFFFFF)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                GlassSelectorCard(
                    icon = Icons.Default.AutoAwesome,
                    title = activeModelLabel,
                    subtitle = "Tap to choose from ${modelsList.size} priority models",
                    startColor = startColor,
                    endColor = endColor,
                    onClick = { showModelSheet = true }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            startColor = startColor,
            endColor = endColor,
            intensity = intensity
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = null,
                        tint = startColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Build Category",
                        color = NovaTextWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                GlassSelectorCard(
                    icon = activeCategoryMeta.icon,
                    title = activeCategoryMeta.title,
                    subtitle = activeCategoryMeta.description,
                    startColor = startColor,
                    endColor = endColor,
                    onClick = { showCategorySheet = true }
                )

                when (viewModel.selectedCategory.value) {
                    BuildCategory.MINECRAFT_PLUGIN -> {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Server Software",
                            color = NovaTextDim,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pluginSoftwares.forEach { software ->
                                SelectableGlassPill(
                                    label = software,
                                    selected = viewModel.mcPluginSoftware.value == software,
                                    startColor = startColor,
                                    endColor = endColor,
                                    onClick = { viewModel.mcPluginSoftware.value = software }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Java Version",
                            color = NovaTextDim,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        GlassSelectorCard(
                            icon = Icons.Default.Code,
                            title = viewModel.selectedJavaVersion.value,
                            subtitle = javaDescriptions[viewModel.selectedJavaVersion.value]
                                ?: "Select JVM target version",
                            startColor = startColor,
                            endColor = endColor,
                            onClick = { showJavaSheet = true }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Minecraft Version",
                            color = NovaTextDim,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        GlassSelectorCard(
                            icon = Icons.Default.Extension,
                            title = "Minecraft ${viewModel.selectedMcVersion.value}",
                            subtitle = "Compatible with ${viewModel.selectedJavaVersion.value}",
                            startColor = startColor,
                            endColor = endColor,
                            onClick = { showMcVersionSheet = true }
                        )
                    }

                    BuildCategory.MINECRAFT_MOD -> {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Mod Loader",
                            color = NovaTextDim,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            modLoaders.forEach { loader ->
                                SelectableGlassPill(
                                    label = loader,
                                    selected = viewModel.mcModLoader.value == loader,
                                    startColor = startColor,
                                    endColor = endColor,
                                    onClick = { viewModel.mcModLoader.value = loader }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Java Version",
                            color = NovaTextDim,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        GlassSelectorCard(
                            icon = Icons.Default.Code,
                            title = viewModel.selectedJavaVersion.value,
                            subtitle = javaDescriptions[viewModel.selectedJavaVersion.value]
                                ?: "Select JVM target version",
                            startColor = startColor,
                            endColor = endColor,
                            onClick = { showJavaSheet = true }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Minecraft Version",
                            color = NovaTextDim,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        GlassSelectorCard(
                            icon = Icons.Default.Memory,
                            title = "Minecraft ${viewModel.selectedMcVersion.value}",
                            subtitle = "Compatible with ${viewModel.selectedJavaVersion.value}",
                            startColor = startColor,
                            endColor = endColor,
                            onClick = { showMcVersionSheet = true }
                        )
                    }

                    BuildCategory.APP_GAME -> {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Target Platform",
                            color = NovaTextDim,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SelectableGlassPill(
                                label = "Android App (Compose)",
                                selected = viewModel.appGameSubMode.value == AppGameSubMode.ANDROID_APP,
                                startColor = startColor,
                                endColor = endColor,
                                onClick = { viewModel.appGameSubMode.value = AppGameSubMode.ANDROID_APP }
                            )
                            SelectableGlassPill(
                                label = "Godot 4 Game",
                                selected = viewModel.appGameSubMode.value == AppGameSubMode.GODOT_GAME,
                                startColor = startColor,
                                endColor = endColor,
                                onClick = { viewModel.appGameSubMode.value = AppGameSubMode.GODOT_GAME }
                            )
                        }

                        if (viewModel.appGameSubMode.value == AppGameSubMode.GODOT_GAME) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Dimension",
                                color = NovaTextDim,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SelectableGlassPill(
                                    label = "2D",
                                    selected = viewModel.godotDimension.value == GodotDimension.TWO_D,
                                    startColor = startColor,
                                    endColor = endColor,
                                    onClick = { viewModel.godotDimension.value = GodotDimension.TWO_D }
                                )
                                SelectableGlassPill(
                                    label = "3D",
                                    selected = viewModel.godotDimension.value == GodotDimension.THREE_D,
                                    startColor = startColor,
                                    endColor = endColor,
                                    onClick = { viewModel.godotDimension.value = GodotDimension.THREE_D }
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Genre",
                                color = NovaTextDim,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                godotGenres.forEach { genre ->
                                    SelectableGlassPill(
                                        label = genre,
                                        selected = viewModel.godotGenre.value == genre,
                                        startColor = startColor,
                                        endColor = endColor,
                                        onClick = { viewModel.godotGenre.value = genre }
                                    )
                                }
                            }
                        }
                    }

                    BuildCategory.PANEL_SCRIPT -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x280B101D))
                                .border(1.dp, startColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = startColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Generates production-ready install.sh, systemd units, and MinxPanel automation scripts.",
                                color = NovaTextDim,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    BuildCategory.MINE_LAUNCHER -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x280B101D))
                                .border(1.dp, startColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Computer,
                                contentDescription = null,
                                tint = startColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Builds a futuristic Minex Edition Launcher for Android with Glass UI and profile management.",
                                color = NovaTextDim,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            startColor = startColor,
            endColor = endColor,
            intensity = intensity
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Project Specification",
                    color = NovaTextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = viewModel.repoName.value,
                    onValueChange = { viewModel.repoName.value = it },
                    label = { Text("Repository / Project Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = viewModel.promptInput.value,
                    onValueChange = { viewModel.promptInput.value = it },
                    label = { Text("Describe features, commands, UI & logic") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (viewModel.isBuilding.value || viewModel.currentBuildStep.value != "Idle") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                startColor = if (viewModel.isBuilding.value) startColor else NovaGreen,
                endColor = endColor,
                intensity = intensity
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = viewModel.currentBuildStep.value,
                            color = NovaTextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${(viewModel.buildProgress.value * 100).toInt()}%",
                            color = startColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { viewModel.buildProgress.value.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = startColor,
                        trackColor = Color(0x33FFFFFF)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlowGradientButton(
                text = if (viewModel.isBuilding.value) "Building..." else "Launch Build",
                onClick = { startBuildExecution() },
                modifier = Modifier.weight(1f),
                startColor = startColor,
                endColor = endColor,
                icon = Icons.Default.RocketLaunch,
                enabled = !viewModel.isBuilding.value,
                height = 52.dp
            )
            if (viewModel.isBuilding.value) {
                Box(
                    modifier = Modifier
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(NovaRed.copy(alpha = 0.22f))
                        .border(1.dp, NovaRed.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .clickable {
                            activeBuildJob?.cancel()
                            viewModel.isBuilding.value = false
                            viewModel.currentBuildStep.value = "Cancelled"
                        }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop build",
                        tint = NovaRed,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showModelSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showModelSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF0E1526),
            contentColor = NovaTextWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Select AI Model",
                    color = NovaTextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "All ${modelsList.size} models in priority order",
                    color = NovaTextDim,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 440.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(modelsList) { index, modelId ->
                        val isSelected = viewModel.activeModel.value == modelId
                        SheetOptionRow(
                            title = "${index + 1}. $modelId",
                            subtitle = if (index == 0) "Primary Priority" else "Priority #${index + 1}",
                            icon = Icons.Default.AutoAwesome,
                            selected = isSelected,
                            startColor = startColor,
                            endColor = endColor,
                            onClick = {
                                viewModel.activeModel.value = modelId
                                prefs.activeModel = modelId
                                showModelSheet = false
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showCategorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF0E1526),
            contentColor = NovaTextWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Select Build Category",
                    color = NovaTextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose what Nova Build AI should generate",
                    color = NovaTextDim,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoryMetas.forEach { meta ->
                        SheetOptionRow(
                            title = meta.title,
                            subtitle = meta.description,
                            icon = meta.icon,
                            selected = viewModel.selectedCategory.value == meta.category,
                            startColor = startColor,
                            endColor = endColor,
                            onClick = {
                                viewModel.selectedCategory.value = meta.category
                                showCategorySheet = false
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showJavaSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showJavaSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF0E1526),
            contentColor = NovaTextWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Select Java Version",
                    color = NovaTextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Clean LTS & modern runtimes (Java 20 removed)",
                    color = NovaTextDim,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    javaVersionsMap.keys.forEach { javaVer ->
                        SheetOptionRow(
                            title = javaVer,
                            subtitle = javaDescriptions[javaVer] ?: "Target JVM runtime",
                            icon = Icons.Default.Code,
                            selected = viewModel.selectedJavaVersion.value == javaVer,
                            startColor = startColor,
                            endColor = endColor,
                            onClick = {
                                viewModel.selectedJavaVersion.value = javaVer
                                val compatible = javaVersionsMap[javaVer].orEmpty()
                                if (compatible.isNotEmpty() && viewModel.selectedMcVersion.value !in compatible) {
                                    viewModel.selectedMcVersion.value = compatible.first()
                                }
                                showJavaSheet = false
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showMcVersionSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showMcVersionSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF0E1526),
            contentColor = NovaTextWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Select Minecraft Version",
                    color = NovaTextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Versions supported by ${viewModel.selectedJavaVersion.value}",
                    color = NovaTextDim,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    mcVersionsForJava.forEach { ver ->
                        SelectableGlassPill(
                            label = ver,
                            selected = viewModel.selectedMcVersion.value == ver,
                            startColor = startColor,
                            endColor = endColor,
                            onClick = {
                                viewModel.selectedMcVersion.value = ver
                                showMcVersionSheet = false
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun GlassSelectorCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    startColor: Color,
    endColor: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0x440B101D),
                        startColor.copy(alpha = 0.08f),
                        endColor.copy(alpha = 0.06f)
                    )
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            startColor.copy(alpha = 0.45f),
                            Color.White.copy(alpha = 0.16f),
                            endColor.copy(alpha = 0.35f)
                        )
                    )
                ),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(
                        listOf(startColor.copy(alpha = 0.22f), endColor.copy(alpha = 0.18f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = startColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = NovaTextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = NovaTextDim,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = "Open selector",
            tint = startColor,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun SheetOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    startColor: Color,
    endColor: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val bg = if (selected) {
        Brush.horizontalGradient(listOf(startColor.copy(alpha = 0.20f), endColor.copy(alpha = 0.16f)))
    } else {
        Brush.horizontalGradient(listOf(Color(0x26FFFFFF).copy(alpha = 0.05f), Color(0x26FFFFFF).copy(alpha = 0.03f)))
    }
    val borderColor = if (selected) startColor.copy(alpha = 0.7f) else Color(0x24FFFFFF)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) startColor.copy(alpha = 0.25f) else Color(0x18FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) startColor else NovaTextDim,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = NovaTextWhite,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = NovaTextDim,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (selected) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Selected",
                tint = startColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SelectableGlassPill(
    label: String,
    selected: Boolean,
    startColor: Color,
    endColor: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(startColor.copy(alpha = 0.28f), endColor.copy(alpha = 0.22f)))
                } else {
                    Brush.horizontalGradient(listOf(Color(0x1AFFFFFF), Color(0x12FFFFFF)))
                }
            )
            .border(
                width = 1.dp,
                color = if (selected) startColor.copy(alpha = 0.8f) else Color(0x28FFFFFF),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (selected) NovaTextWhite else NovaTextDim,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
