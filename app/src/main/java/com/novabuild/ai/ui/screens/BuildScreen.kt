package com.novabuild.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novabuild.ai.data.model.AppGameSubMode
import com.novabuild.ai.data.model.BuildCategory
import com.novabuild.ai.data.model.GodotDimension
import com.novabuild.ai.ui.components.GlassCard
import com.novabuild.ai.ui.components.GlowGradientButton
import com.novabuild.ai.ui.theme.NovaAmber
import com.novabuild.ai.ui.theme.NovaDarkBg
import com.novabuild.ai.ui.theme.NovaGreen
import com.novabuild.ai.ui.theme.NovaRed
import com.novabuild.ai.ui.theme.NovaTextDim
import com.novabuild.ai.ui.theme.NovaTextWhite
import com.novabuild.ai.viewmodel.NovaBuildViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuildScreen(viewModel: NovaBuildViewModel) {
    val startColor = viewModel.startColor.value
    val endColor = viewModel.endColor.value
    val intensity = viewModel.colorIntensity.value

    val scrollState = rememberScrollState()

    val javaVersionsMap = mapOf(
        "Java 27" to listOf("26.3", "26.2", "26.1.2", "26.1"),
        "Java 25" to listOf("26.3", "26.2", "26.1.2", "26.1"),
        "Java 21" to listOf("1.21.11", "1.21.10", "1.21.9", "1.21.8", "1.21.7", "1.21.6", "1.21.5", "1.21.4", "1.21.3", "1.21.2", "1.21.1", "1.21"),
        "Java 17" to listOf(
            "1.20.6", "1.20.5", "1.20.4", "1.20.3", "1.20.2", "1.20.1", "1.20",
            "1.19.4", "1.19.3", "1.19.2", "1.19.1", "1.19",
            "1.18.2", "1.18.1", "1.18", "1.17.1", "1.17"
        )
    )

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Nova Build Studio",
                            color = NovaTextWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Active: ${viewModel.activeModel.value}",
                            color = startColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Fallback", color = NovaTextDim, fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = viewModel.autoFallback.value,
                            onCheckedChange = { viewModel.toggleAutoFallback(it) },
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    viewModel.modelPriorityOrder.forEachIndexed { index, model ->
                        val selected = viewModel.activeModel.value == model
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) {
                                        Brush.horizontalGradient(listOf(startColor, endColor))
                                    } else {
                                        Brush.horizontalGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF)))
                                    }
                                )
                                .clickable { viewModel.selectActiveModel(model) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${index + 1}. $model",
                                color = if (selected) Color.Black else NovaTextWhite,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        if (viewModel.updatingProjectId.value != null) {
            Spacer(modifier = Modifier.height(12.dp))
            GlassCard(
                startColor = NovaAmber,
                endColor = startColor,
                intensity = intensity
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = NovaAmber, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = "Update Mode Active", color = NovaAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = viewModel.updatingProjectName.value ?: "", color = NovaTextWhite, fontSize = 13.sp)
                        }
                    }
                    IconButton(onClick = { viewModel.cancelUpdateMode() }) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel Update", tint = NovaTextWhite)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(text = "Build Category", color = NovaTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BuildCategory.entries.forEach { category ->
                val selected = viewModel.selectedCategory.value == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) startColor.copy(alpha = 0.22f) else Color(0x18FFFFFF))
                        .border(
                            BorderStroke(1.dp, if (selected) startColor else Color(0x28FFFFFF)),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.selectedCategory.value = category }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = category.label,
                        color = if (selected) startColor else NovaTextWhite,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                when (viewModel.selectedCategory.value) {
                    BuildCategory.MINECRAFT_PLUGIN, BuildCategory.MINECRAFT_MOD -> {
                        val isPlugin = viewModel.selectedCategory.value == BuildCategory.MINECRAFT_PLUGIN
                        Text(
                            text = if (isPlugin) "Server Software" else "Mod Loader",
                            color = startColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val targets = if (isPlugin) listOf("Paper", "Spigot", "Purpur") else listOf("Fabric", "NeoForge", "Forge", "Quilt")
                        val currentTarget = if (isPlugin) viewModel.mcPluginSoftware.value else viewModel.mcModLoader.value
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            targets.forEach { target ->
                                val selected = currentTarget == target
                                SelectableChip(
                                    label = target,
                                    selected = selected,
                                    accent = startColor,
                                    onClick = {
                                        if (isPlugin) viewModel.mcPluginSoftware.value = target else viewModel.mcModLoader.value = target
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Java Version", color = startColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            javaVersionsMap.keys.forEach { javaVer ->
                                val selected = viewModel.selectedJavaVersion.value == javaVer
                                SelectableChip(
                                    label = javaVer,
                                    selected = selected,
                                    accent = endColor,
                                    onClick = {
                                        viewModel.selectedJavaVersion.value = javaVer
                                        val versions = javaVersionsMap[javaVer].orEmpty()
                                        if (versions.isNotEmpty() && viewModel.selectedMcVersion.value !in versions) {
                                            viewModel.selectedMcVersion.value = versions.first()
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Minecraft Version", color = startColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        val mcList = javaVersionsMap[viewModel.selectedJavaVersion.value] ?: javaVersionsMap["Java 21"].orEmpty()
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            mcList.forEach { ver ->
                                SelectableChip(
                                    label = ver,
                                    selected = viewModel.selectedMcVersion.value == ver,
                                    accent = startColor,
                                    onClick = { viewModel.selectedMcVersion.value = ver }
                                )
                            }
                        }
                    }

                    BuildCategory.APP_GAME -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Games, contentDescription = null, tint = startColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "App & Godot 4 Studio", color = startColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SelectableChip(
                                label = "Android App",
                                selected = viewModel.appGameSubMode.value == AppGameSubMode.ANDROID_APP,
                                accent = startColor,
                                onClick = { viewModel.appGameSubMode.value = AppGameSubMode.ANDROID_APP }
                            )
                            SelectableChip(
                                label = "Godot 4 Game",
                                selected = viewModel.appGameSubMode.value == AppGameSubMode.GODOT_GAME,
                                accent = startColor,
                                onClick = { viewModel.appGameSubMode.value = AppGameSubMode.GODOT_GAME }
                            )
                        }
                        if (viewModel.appGameSubMode.value == AppGameSubMode.GODOT_GAME) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = "Dimension", color = NovaTextDim, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SelectableChip(
                                    label = "2D",
                                    selected = viewModel.godotDimension.value == GodotDimension.TWO_D,
                                    accent = endColor,
                                    onClick = { viewModel.godotDimension.value = GodotDimension.TWO_D }
                                )
                                SelectableChip(
                                    label = "3D",
                                    selected = viewModel.godotDimension.value == GodotDimension.THREE_D,
                                    accent = endColor,
                                    onClick = { viewModel.godotDimension.value = GodotDimension.THREE_D }
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = "Genre", color = NovaTextDim, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Survival / RPG", "Platformer", "FPS / Arena", "Puzzle", "Simulation").forEach { genre ->
                                    SelectableChip(
                                        label = genre,
                                        selected = viewModel.godotGenre.value == genre,
                                        accent = startColor,
                                        onClick = { viewModel.godotGenre.value = genre }
                                    )
                                }
                            }
                        }
                    }

                    BuildCategory.PANEL_SCRIPT -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Terminal, contentDescription = null, tint = startColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "MinxPanel / install.sh Automation", color = startColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Generates installer scripts (install.sh), Docker/systemd configs, firewall rules, and deployment dashboards.",
                            color = NovaTextDim,
                            fontSize = 12.sp
                        )
                    }

                    BuildCategory.MINE_LAUNCHER -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Computer, contentDescription = null, tint = startColor, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Minex Edition Launcher", color = startColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Futuristic Minecraft Android Glass Launcher Edition with modpack manager, account hub, and custom theme presets.",
                            color = NovaTextDim,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = viewModel.repoName.value,
            onValueChange = { viewModel.repoName.value = it },
            label = { Text("Project / Repository Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = viewModel.promptInput.value,
            onValueChange = { viewModel.promptInput.value = it },
            label = { Text("Describe what to build...") },
            minLines = 4,
            maxLines = 8,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors
        )

        if (viewModel.isBuilding.value || viewModel.currentBuildStep.value != "Idle") {
            Spacer(modifier = Modifier.height(14.dp))
            GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = viewModel.currentBuildStep.value,
                            color = if (viewModel.currentBuildStep.value.startsWith("Failed")) NovaRed else NovaGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${(viewModel.buildProgress.value * 100).toInt()}%",
                            color = NovaTextWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { viewModel.buildProgress.value },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = startColor,
                        trackColor = Color(0x33FFFFFF)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (viewModel.isBuilding.value) {
            GlowGradientButton(
                text = "Stop Build",
                onClick = { viewModel.stopBuild() },
                modifier = Modifier.fillMaxWidth(),
                startColor = NovaRed,
                endColor = NovaAmber,
                icon = Icons.Default.Stop
            )
        } else {
            GlowGradientButton(
                text = if (viewModel.updatingProjectId.value != null) "Update Project" else "Launch Build",
                onClick = { viewModel.startBuild() },
                modifier = Modifier.fillMaxWidth(),
                startColor = startColor,
                endColor = endColor,
                icon = if (viewModel.updatingProjectId.value != null) Icons.Default.Build else Icons.Default.AutoAwesome
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) accent.copy(alpha = 0.25f) else Color(0x18FFFFFF))
            .border(
                BorderStroke(1.dp, if (selected) accent else Color(0x28FFFFFF)),
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) accent else NovaTextWhite,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
