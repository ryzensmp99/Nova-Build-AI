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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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

    // Java -> Exact Full Versions Map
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Top Glass Bar: Active Model Selector + Fallback Toggle
        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ACTIVE AI ENGINE",
                            color = NovaTextDim,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = viewModel.activeModel.value,
                            color = startColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Auto Fallback",
                            color = NovaTextWhite,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Switch(
                            checked = viewModel.autoFallback.value,
                            onCheckedChange = { viewModel.autoFallback.value = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = startColor
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                // Horizontal 12 models quick pill row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    viewModel.modelPriorityOrder.forEachIndexed { index, modelName ->
                        val isSelected = modelName == viewModel.activeModel.value
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected)
                                        Brush.horizontalGradient(listOf(startColor, endColor))
                                    else
                                        Brush.linearGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF)))
                                )
                                .clickable { viewModel.activeModel.value = modelName }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "#${index + 1} $modelName",
                                color = if (isSelected) Color.Black else NovaTextWhite,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Update Mode Banner (if editing existing project)
        if (viewModel.updatingProjectId.value != null) {
            GlassCard(
                startColor = NovaAmber,
                endColor = NovaRed,
                intensity = intensity
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = NovaAmber)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Updating Mode",
                                color = NovaAmber,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = viewModel.updatingProjectName.value ?: "Project",
                                color = NovaTextWhite,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x33FF0000))
                            .clickable { viewModel.cancelUpdateMode() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(text = "Cancel Edit", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Category Selector Chips
        Text(text = "1. Build Category", color = NovaTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BuildCategory.values().forEach { category ->
                val selected = viewModel.selectedCategory.value == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) Brush.horizontalGradient(listOf(startColor, endColor))
                            else Brush.linearGradient(listOf(Color(0x1AFFFFFF), Color(0x10FFFFFF)))
                        )
                        .border(
                            1.dp,
                            if (selected) startColor else Color(0x22FFFFFF),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.selectedCategory.value = category }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = category.label,
                        color = if (selected) Color.Black else NovaTextWhite,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Category Configuration Box
        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                when (viewModel.selectedCategory.value) {
                    BuildCategory.MINECRAFT_PLUGIN -> {
                        Text(text = "Server Software:", color = NovaTextDim, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Paper", "Spigot", "Purpur").forEach { sw ->
                                val isSw = viewModel.mcPluginSoftware.value == sw
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSw) startColor else Color(0x22FFFFFF))
                                        .clickable { viewModel.mcPluginSoftware.value = sw }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(text = sw, color = if (isSw) Color.Black else NovaTextWhite, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Java Version Target:", color = NovaTextDim, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Java 27", "Java 25", "Java 21", "Java 17").forEach { jv ->
                                val isJv = viewModel.selectedJavaVersion.value == jv
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isJv) endColor else Color(0x22FFFFFF))
                                        .clickable {
                                            viewModel.selectedJavaVersion.value = jv
                                            viewModel.selectedMcVersion.value = javaVersionsMap[jv]?.firstOrNull() ?: "1.21.4"
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(text = jv, color = if (isJv) Color.White else NovaTextWhite, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Full Minecraft Version Selector (Every version explicit):", color = NovaTextDim, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        val currentVersionList = javaVersionsMap[viewModel.selectedJavaVersion.value] ?: emptyList()
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            currentVersionList.forEach { mcVer ->
                                val isVer = viewModel.selectedMcVersion.value == mcVer
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isVer) startColor else Color(0x18FFFFFF))
                                        .clickable { viewModel.selectedMcVersion.value = mcVer }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(text = mcVer, color = if (isVer) Color.Black else NovaTextWhite, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    BuildCategory.MINECRAFT_MOD -> {
                        Text(text = "Mod Loader:", color = NovaTextDim, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Fabric", "NeoForge", "Forge", "Quilt").forEach { loader ->
                                val isLoader = viewModel.mcModLoader.value == loader
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isLoader) startColor else Color(0x22FFFFFF))
                                        .clickable { viewModel.mcModLoader.value = loader }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(text = loader, color = if (isLoader) Color.Black else NovaTextWhite, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Java Version Target:", color = NovaTextDim, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Java 27", "Java 25", "Java 21", "Java 17").forEach { jv ->
                                val isJv = viewModel.selectedJavaVersion.value == jv
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isJv) endColor else Color(0x22FFFFFF))
                                        .clickable {
                                            viewModel.selectedJavaVersion.value = jv
                                            viewModel.selectedMcVersion.value = javaVersionsMap[jv]?.firstOrNull() ?: "1.21.4"
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(text = jv, color = if (isJv) Color.White else NovaTextWhite, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Select Exact MC Version:", color = NovaTextDim, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        val currentVersionList = javaVersionsMap[viewModel.selectedJavaVersion.value] ?: emptyList()
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            currentVersionList.forEach { mcVer ->
                                val isVer = viewModel.selectedMcVersion.value == mcVer
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isVer) startColor else Color(0x18FFFFFF))
                                        .clickable { viewModel.selectedMcVersion.value = mcVer }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(text = mcVer, color = if (isVer) Color.Black else NovaTextWhite, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    BuildCategory.APP_GAME -> {
                        Text(text = "Mode: Android App vs Godot Engine 4 Game", color = NovaTextDim, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(AppGameSubMode.ANDROID_APP to "Native Android App", AppGameSubMode.GODOT_GAME to "Godot Engine 4").forEach { (mode, title) ->
                                val isMode = viewModel.appGameSubMode.value == mode
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isMode) startColor else Color(0x22FFFFFF))
                                        .clickable { viewModel.appGameSubMode.value = mode }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(text = title, color = if (isMode) Color.Black else NovaTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (viewModel.appGameSubMode.value == AppGameSubMode.GODOT_GAME) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(text = "Godot Dimension & Genre:", color = NovaTextDim, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(GodotDimension.TWO_D to "2D Engine", GodotDimension.THREE_D to "3D Engine").forEach { (dim, label) ->
                                    val isDim = viewModel.godotDimension.value == dim
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isDim) endColor else Color(0x22FFFFFF))
                                            .clickable { viewModel.godotDimension.value = dim }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(text = label, color = Color.White, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    BuildCategory.PANEL_SCRIPT -> {
                        Text(text = "Panel Generator:", color = NovaTextDim, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Includes install.sh, systemd daemon script, and Web HTML dashboard interface.",
                            color = NovaTextWhite,
                            fontSize = 12.sp
                        )
                    }

                    BuildCategory.MINE_LAUNCHER -> {
                        Text(text = "Minex Launcher Edition:", color = NovaTextDim, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Futuristic Android Minecraft Launcher with full glassmorphic UI, Auth, and runtime management.",
                            color = NovaTextWhite,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // GitHub Repo Input
        Text(text = "2. Repository / Build Name", color = NovaTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = viewModel.repoName.value,
            onValueChange = { viewModel.repoName.value = it },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = startColor,
                unfocusedBorderColor = Color(0x33FFFFFF),
                focusedTextColor = NovaTextWhite,
                unfocusedTextColor = NovaTextWhite
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Prompt Editor
        Text(text = "3. AI Build Prompt & Feature Requirements", color = NovaTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = viewModel.promptInput.value,
            onValueChange = { viewModel.promptInput.value = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            placeholder = { Text("Describe features, commands, events, config files, permissions, UI styles...", color = NovaTextDim) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = startColor,
                unfocusedBorderColor = Color(0x33FFFFFF),
                focusedTextColor = NovaTextWhite,
                unfocusedTextColor = NovaTextWhite
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Build Progress Bar when building
        if (viewModel.isBuilding.value) {
            GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = viewModel.currentBuildStep.value, color = NovaTextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = startColor, strokeWidth = 2.dp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = viewModel.buildProgress.value,
                        modifier = Modifier.fillMaxWidth(),
                        color = startColor,
                        trackColor = Color(0x33FFFFFF)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Action Buttons: Start Build & Cancel Build
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlowGradientButton(
                text = if (viewModel.isBuilding.value) "Generating..." else "Start Build",
                onClick = { viewModel.startBuild() },
                modifier = Modifier.weight(1f),
                startColor = startColor,
                endColor = endColor,
                icon = Icons.Default.AutoAwesome,
                enabled = !viewModel.isBuilding.value
            )
            if (viewModel.isBuilding.value) {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x33FF3366))
                        .border(1.dp, NovaRed, RoundedCornerShape(14.dp))
                        .clickable { viewModel.cancelBuild() }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Stop, contentDescription = null, tint = NovaRed)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Cancel", color = NovaRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
