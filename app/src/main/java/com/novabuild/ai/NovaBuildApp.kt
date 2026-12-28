package com.novabuild.ai

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
                            onViewLogs = { logsProject = it }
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
fun FloatingGlassBottomNav(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    startColor: Color,
    endColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        val shape = RoundedCornerShape(22.dp)
        val borderBrush = Brush.horizontalGradient(listOf(startColor.copy(alpha = 0.4f), endColor.copy(alpha = 0.4f)))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Color(0xE60D1322))
                .border(1.dp, borderBrush, shape)
                .padding(vertical = 8.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.values().forEach { tab ->
                val selected = currentTab == tab
                val pillShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(
                            if (selected) Brush.horizontalGradient(listOf(startColor.copy(alpha = 0.25f), endColor.copy(alpha = 0.25f)))
                            else Color.Transparent
                        )
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.title,
                            tint = if (selected) startColor else NovaTextDim,
                            modifier = Modifier.size(20.dp)
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.title,
                                color = NovaTextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
