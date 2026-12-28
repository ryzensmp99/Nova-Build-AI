package com.novabuild.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novabuild.ai.data.model.ColorIntensity
import com.novabuild.ai.data.model.ThemePresets
import com.novabuild.ai.ui.components.GlassCard
import com.novabuild.ai.ui.components.GlowGradientButton
import com.novabuild.ai.ui.theme.NovaDarkBg
import com.novabuild.ai.ui.theme.NovaGreen
import com.novabuild.ai.ui.theme.NovaRed
import com.novabuild.ai.ui.theme.NovaTextDim
import com.novabuild.ai.ui.theme.NovaTextWhite
import com.novabuild.ai.viewmodel.NovaBuildViewModel

@Composable
fun SettingsScreen(viewModel: NovaBuildViewModel) {
    val startColor = viewModel.startColor.value
    val endColor = viewModel.endColor.value
    val intensity = viewModel.colorIntensity.value

    var showApiKey by remember { mutableStateOf(false) }
    var showGhToken by remember { mutableStateOf(false) }

    var localKey by remember { mutableStateOf(viewModel.bansosApiKey.value) }
    var localBaseUrl by remember { mutableStateOf(viewModel.baseUrl.value) }
    var localGhToken by remember { mutableStateOf(viewModel.githubToken.value) }
    var localGhOwner by remember { mutableStateOf(viewModel.githubOwner.value) }

    val scrollState = rememberScrollState()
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
        Text(text = "Credentials & Studio Settings", color = NovaTextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                Text(text = "Bansos.gratis API Configuration", color = startColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = localBaseUrl,
                    onValueChange = { localBaseUrl = it },
                    label = { Text("Base URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = localKey,
                    onValueChange = { localKey = it },
                    label = { Text("Bansos API Key") },
                    singleLine = true,
                    visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showApiKey = !showApiKey }) {
                            Icon(
                                imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle API Key",
                                tint = NovaTextDim
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "GitHub Automation", color = endColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = localGhOwner,
                    onValueChange = { localGhOwner = it },
                    label = { Text("GitHub Owner / Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = localGhToken,
                    onValueChange = { localGhToken = it },
                    label = { Text("GitHub Personal Access Token") },
                    singleLine = true,
                    visualTransformation = if (showGhToken) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showGhToken = !showGhToken }) {
                            Icon(
                                imageVector = if (showGhToken) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Token",
                                tint = NovaTextDim
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )
                Spacer(modifier = Modifier.height(12.dp))
                GlowGradientButton(
                    text = "Save Credentials",
                    onClick = {
                        viewModel.saveCredentials(localKey, localBaseUrl, localGhToken, localGhOwner)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    startColor = startColor,
                    endColor = endColor,
                    icon = Icons.Default.Save
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x22FFFFFF))
                            .clickable {
                                viewModel.saveCredentials(localKey, localBaseUrl, localGhToken, localGhOwner)
                                viewModel.testBansosConnection()
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Test Bansos", color = startColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x22FFFFFF))
                            .clickable {
                                viewModel.saveCredentials(localKey, localBaseUrl, localGhToken, localGhOwner)
                                viewModel.testGithubConnection()
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Test GitHub", color = endColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                viewModel.bansosTestStatus.value?.let { status ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bansos: $status",
                        color = if (status.startsWith("Connected")) NovaGreen else NovaRed,
                        fontSize = 11.sp
                    )
                }
                viewModel.githubTestStatus.value?.let { status ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "GitHub: $status",
                        color = if (status.contains("verified")) NovaGreen else NovaRed,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                Text(text = "Automation & Engine", color = startColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                SettingsToggleRow(
                    title = "Auto / Smart Fallback",
                    checked = viewModel.autoFallback.value,
                    accent = startColor,
                    onCheckedChange = { viewModel.toggleAutoFallback(it) }
                )
                SettingsToggleRow(
                    title = "Auto-Fix CI Errors",
                    checked = viewModel.autoFixCi.value,
                    accent = startColor,
                    onCheckedChange = { viewModel.toggleAutoFixCi(it) }
                )
                SettingsToggleRow(
                    title = "Haptics Feedback",
                    checked = viewModel.hapticsEnabled.value,
                    accent = startColor,
                    onCheckedChange = { viewModel.toggleHaptics(it) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Request Timeout (${viewModel.timeoutSeconds.value}s)", color = NovaTextDim, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15, 30, 45, 60, 90, 120).forEach { sec ->
                        val selected = viewModel.timeoutSeconds.value == sec
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) startColor.copy(alpha = 0.25f) else Color(0x18FFFFFF))
                                .clickable { viewModel.setTimeoutSeconds(sec) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${sec}s",
                                color = if (selected) startColor else NovaTextWhite,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "12-Model Priority (Power -> Fast)", color = startColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Row {
                        IconButton(onClick = { viewModel.syncModelsFromBansos() }) {
                            Icon(Icons.Default.CloudSync, contentDescription = "Sync", tint = startColor, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { viewModel.resetModelPriority() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = NovaTextWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                viewModel.modelPriorityOrder.forEachIndexed { index, model ->
                    val isActive = viewModel.activeModel.value == model
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isActive) startColor.copy(alpha = 0.16f) else Color(0x14FFFFFF))
                            .clickable { viewModel.selectActiveModel(model) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${index + 1}",
                            color = startColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(26.dp)
                        )
                        Text(
                            text = model,
                            color = if (isActive) NovaTextWhite else NovaTextDim,
                            fontSize = 12.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.moveModelUp(index) },
                            enabled = index > 0,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.ArrowUpward,
                                contentDescription = "Move Up",
                                tint = if (index > 0) NovaTextWhite else Color(0x33FFFFFF),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.moveModelDown(index) },
                            enabled = index < viewModel.modelPriorityOrder.lastIndex,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.ArrowDownward,
                                contentDescription = "Move Down",
                                tint = if (index < viewModel.modelPriorityOrder.lastIndex) NovaTextWhite else Color(0x33FFFFFF),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                Text(text = "Dual-Color Theme & Glass Intensity", color = startColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemePresets.presets.forEach { preset ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { viewModel.setTheme(preset.startColor, preset.endColor) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(preset.startColor, preset.endColor)))
                                    .border(
                                        BorderStroke(2.dp, if (startColor == preset.startColor && endColor == preset.endColor) Color.White else Color.Transparent),
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = preset.name.substringBefore(" "), color = NovaTextDim, fontSize = 10.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Color Intensity", color = NovaTextDim, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ColorIntensity.entries.forEach { option ->
                        val selected = intensity == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) startColor.copy(alpha = 0.25f) else Color(0x18FFFFFF))
                                .border(
                                    BorderStroke(1.dp, if (selected) startColor else Color(0x28FFFFFF)),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { viewModel.setIntensity(option) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option.displayName,
                                color = if (selected) startColor else NovaTextWhite,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = NovaTextWhite, fontSize = 13.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = accent,
                uncheckedThumbColor = NovaTextDim,
                uncheckedTrackColor = Color(0x33FFFFFF)
            )
        )
    }
}
