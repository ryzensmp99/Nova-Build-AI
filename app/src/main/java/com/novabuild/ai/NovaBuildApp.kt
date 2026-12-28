package com.novabuild.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novabuild.ai.data.model.ProjectItem
import com.novabuild.ai.ui.screens.BuildScreen
import com.novabuild.ai.ui.screens.LiveScreen
import com.novabuild.ai.ui.screens.LogsViewerScreen
import com.novabuild.ai.ui.screens.ProjectDetailScreen
import com.novabuild.ai.ui.screens.ProjectsScreen
import com.novabuild.ai.ui.screens.SettingsScreen
import com.novabuild.ai.ui.screens.SplashScreen
import com.novabuild.ai.ui.theme.NovaDarkBg
import com.novabuild.ai.ui.theme.NovaTextDim
import com.novabuild.ai.ui.theme.NovaTextWhite
import com.novabuild.ai.viewmodel.NovaBuildViewModel

enum class AppTab(val title: String, val icon: ImageVector) {
    BUILD("Build", Icons.Default.Build),
    PROJECTS("Projects", Icons.Default.Folder),
    LIVE("Live", Icons.Default.Terminal),
    SETTINGS("Settings", Icons.Default.Settings)
}

@Composable
fun NovaBuildApp(viewModel: NovaBuildViewModel) {
    var showSplash by remember { mutableStateOf(true) }
    var currentTab by remember { mutableStateOf(AppTab.BUILD) }
    var previewProject by remember { mutableStateOf<ProjectItem?>(null) }
    var logsProject by remember { mutableStateOf<ProjectItem?>(null) }

    val startColor = viewModel.startColor.value
    val endColor = viewModel.endColor.value

    if (showSplash) {
        SplashScreen(
            startColor = startColor,
            endColor = endColor,
            onSplashFinished = { showSplash = false }
        )
    } else {
        Scaffold(
            containerColor = NovaDarkBg,
            bottomBar = {
                if (previewProject == null && logsProject == null) {
                    FloatingGlassBottomNav(
                        currentTab = currentTab,
                        onTabSelected = { currentTab = it },
                        startColor = startColor,
                        endColor = endColor
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (previewProject != null) {
                    ProjectDetailScreen(
                        project = previewProject!!,
                        viewModel = viewModel,
                        onDoneLoadToBuild = {
                            previewProject = null
                            currentTab = AppTab.BUILD
                        },
                        onBack = { previewProject = null }
                    )
                } else if (logsProject != null) {
                    LogsViewerScreen(
                        project = logsProject!!,
                        viewModel = viewModel,
                        onBack = { logsProject = null }
                    )
                } else {
                    when (currentTab) {
                        AppTab.BUILD -> BuildScreen(viewModel = viewModel)
                        AppTab.PROJECTS -> ProjectsScreen(
                            viewModel = viewModel,
                            onOpenProjectDetail = { previewProject = it },
                            onViewLogs = { logsProject = it },
                            onUpdateProject = {
                                viewModel.loadProjectForUpdate(it)
                                currentTab = AppTab.BUILD
                            }
                        )
                        AppTab.LIVE -> LiveScreen(viewModel = viewModel)
                        AppTab.SETTINGS -> SettingsScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingGlassBottomNav(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    startColor: Color,
    endColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xE60B101D), Color(0xE610182E))
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(startColor.copy(alpha = 0.45f), Color.White.copy(alpha = 0.16f), endColor.copy(alpha = 0.45f))
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = currentTab == tab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onTabSelected(tab) }
                        .background(
                            if (isSelected) {
                                Brush.horizontalGradient(listOf(startColor.copy(alpha = 0.2f), endColor.copy(alpha = 0.2f)))
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        tint = if (isSelected) startColor else NovaTextDim,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.title,
                        color = if (isSelected) NovaTextWhite else NovaTextDim,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}
