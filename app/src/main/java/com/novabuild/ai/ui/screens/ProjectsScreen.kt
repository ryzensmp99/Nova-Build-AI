package com.novabuild.ai.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SnippetFolder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novabuild.ai.data.model.BuildCategory
import com.novabuild.ai.data.model.ProjectItem
import com.novabuild.ai.ui.components.GlassCard
import com.novabuild.ai.ui.theme.NovaDarkBg
import com.novabuild.ai.ui.theme.NovaGreen
import com.novabuild.ai.ui.theme.NovaRed
import com.novabuild.ai.ui.theme.NovaTextDim
import com.novabuild.ai.ui.theme.NovaTextWhite
import com.novabuild.ai.viewmodel.NovaBuildViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProjectsScreen(
    viewModel: NovaBuildViewModel,
    onOpenProjectDetail: (ProjectItem) -> Unit,
    onViewLogs: (ProjectItem) -> Unit,
    onUpdateProject: (ProjectItem) -> Unit = {}
) {
    val context = LocalContext.current
    val startColor = viewModel.startColor.value
    val endColor = viewModel.endColor.value
    val intensity = viewModel.colorIntensity.value

    var selectedFilter by remember { mutableStateOf("All") }
    val filterChips = listOf("All", "Plugins", "Mods", "Apps", "Games", "Panels", "Launcher")
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

    val filteredProjects = viewModel.projectsList.filter { proj ->
        when (selectedFilter) {
            "All" -> true
            "Plugins" -> proj.category == BuildCategory.MINECRAFT_PLUGIN
            "Mods" -> proj.category == BuildCategory.MINECRAFT_MOD
            "Apps" -> proj.category == BuildCategory.APP_GAME && proj.targetSoftware.contains("App", ignoreCase = true)
            "Games" -> proj.category == BuildCategory.APP_GAME && proj.targetSoftware.contains("Godot", ignoreCase = true)
            "Panels" -> proj.category == BuildCategory.PANEL_SCRIPT
            "Launcher" -> proj.category == BuildCategory.MINE_LAUNCHER
            else -> true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBg)
            .padding(16.dp)
    ) {
        Text(
            text = "Project Manager & Hub",
            color = NovaTextWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterChips.forEach { chip ->
                val isSelected = selectedFilter == chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) {
                                Brush.horizontalGradient(listOf(startColor, endColor))
                            } else {
                                Brush.horizontalGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF)))
                            }
                        )
                        .clickable { selectedFilter = chip }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = chip,
                        color = if (isSelected) Color.Black else NovaTextWhite,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (filteredProjects.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SnippetFolder,
                        contentDescription = null,
                        tint = NovaTextDim,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "No projects found for '$selectedFilter'", color = NovaTextDim, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filteredProjects, key = { it.id }) { project ->
                    var menuExpanded by remember { mutableStateOf(false) }
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProjectDetail(project) },
                        startColor = startColor,
                        endColor = endColor,
                        intensity = intensity
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = project.name,
                                        color = NovaTextWhite,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (project.status == "Failed") NovaRed.copy(alpha = 0.2f)
                                                else NovaGreen.copy(alpha = 0.2f)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = project.status,
                                            color = if (project.status == "Failed") NovaRed else NovaGreen,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${project.category.label} • ${project.targetSoftware}",
                                    color = startColor,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "${project.javaVersion} • MC ${project.mcVersion} • ${dateFormat.format(Date(project.lastUpdated))}",
                                    color = NovaTextDim,
                                    fontSize = 11.sp
                                )
                            }

                            Box {
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = NovaTextWhite)
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Project Details") },
                                        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            onOpenProjectDetail(project)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("View Logs") },
                                        leadingIcon = { Icon(Icons.Default.SnippetFolder, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            onViewLogs(project)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Update Mode") },
                                        leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            onUpdateProject(project)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Copy Summary") },
                                        leadingIcon = { Icon(Icons.Default.FileDownload, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(
                                                ClipData.newPlainText(project.name, project.generatedFilesSummary)
                                            )
                                            Toast.makeText(context, "Summary copied", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete", color = NovaRed) },
                                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = NovaRed) },
                                        onClick = {
                                            menuExpanded = false
                                            viewModel.deleteProject(project.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
