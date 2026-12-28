package com.novabuild.ai.ui.screens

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(text = "Credentials & Studio Settings", color = NovaTextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(14.dp))

        // 1. Credentials Card
        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                Text(text = "Bansos.gratis API Configuration", color = startColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = localBaseUrl,
                    onValueChange = { localBaseUrl = it },
                    label = { Text("Base URL") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = startColor, unfocusedBorderColor = Color(0x33FFFFFF)),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = localKey,
                    onValueChange = { localKey = it },
                    label = { Text("Bansos API Key") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showApiKey = !showApiKey }) {
                            Icon(if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = NovaTextDim)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = startColor, unfocusedBorderColor = Color(0x33FFFFFF)),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(text = "GitHub CI / Actions Integration", color = endColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = localGhOwner,
                    onValueChange = { localGhOwner = it },
                    label = { Text("GitHub Owner / Username") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = startColor, unfocusedBorderColor = Color(0x33FFFFFF)),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = localGhToken,
                    onValueChange = { localGhToken = it },
                    label = { Text("GitHub Personal Access Token") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (showGhToken) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showGhToken = !showGhToken }) {
                            Icon(if (showGhToken) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = NovaTextDim)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = startColor, unfocusedBorderColor = Color(0x33FFFFFF)),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlowGradientButton(
                        text = "Save Credentials",
                        onClick = { viewModel.saveCredentials(localKey, localBaseUrl, localGhToken, localGhOwner) },
                        modifier = Modifier.weight(1f),
                        startColor = startColor,
                        endColor = endColor,
                        icon = Icons.Default.Save
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x22FFFFFF))
                            .clickable { viewModel.testBansosConnection() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Test Bansos", color = NovaTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x22FFFFFF))
                            .clickable { viewModel.testGithubConnection() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Test GitHub", color = NovaTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x22FFFFFF))
                            .clickable { viewModel.fetchLive12Models() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Fetch Models", color = NovaTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (viewModel.bansosTestStatus.value != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = viewModel.bansosTestStatus.value.orEmpty(), color = NovaGreen, fontSize = 11.sp)
                }
                if (viewModel.githubTestStatus.value != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = viewModel.githubTestStatus.value.orEmpty(), color = NovaGreen, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2. Exact 12-Model Priority Engine
        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "12-Model Priority List", color = startColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Most Powerful (#1) -> Fastest (#12)", color = NovaTextDim, fontSize = 11.sp)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x22FFFFFF))
                            .clickable { viewModel.resetModelPriority() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = NovaTextWhite, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Reset", color = NovaTextWhite, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                viewModel.modelPriorityOrder.forEachIndexed { index, modelName ->
                    val isActive = modelName == viewModel.activeModel.value
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isActive) startColor.copy(alpha = 0.2f) else Color(0x11FFFFFF))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "#${index + 1}", color = startColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = modelName, color = NovaTextWhite, fontSize = 13.sp, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal)
                        }
                        Row {
                            IconButton(
                                onClick = { viewModel.moveModelUp(index) },
                                modifier = Modifier.size(24.dp),
                                enabled = index > 0
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = "Up", tint = if (index > 0) NovaTextWhite else NovaTextDim)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = { viewModel.moveModelDown(index) },
                                modifier = Modifier.size(24.dp),
                                enabled = index < viewModel.modelPriorityOrder.size - 1
                            ) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = "Down", tint = if (index < viewModel.modelPriorityOrder.size - 1) NovaTextWhite else NovaTextDim)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 3. Engine Toggles
        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                Text(text = "Engine Automation Preferences", color = startColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Auto Model Fallback (1->12)", color = NovaTextWhite, fontSize = 13.sp)
                    Switch(
                        checked = viewModel.autoFallback.value,
                        onCheckedChange = { viewModel.autoFallback.value = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = startColor)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Auto-Fix CI Build Failures", color = NovaTextWhite, fontSize = 13.sp)
                    Switch(
                        checked = viewModel.autoFixCi.value,
                        onCheckedChange = { viewModel.autoFixCi.value = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = startColor)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "UI Haptic Feedback", color = NovaTextWhite, fontSize = 13.sp)
                    Switch(
                        checked = viewModel.hapticsEnabled.value,
                        onCheckedChange = { viewModel.hapticsEnabled.value = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = startColor)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 4. Dual-Color Gradient Theme Studio + Intensity Control
        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                Text(text = "Dual-Color Gradient Theme Studio", color = startColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                // Live Gradient Preview Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(listOf(startColor, endColor)))
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Built-in Theme Presets:", color = NovaTextDim, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemePresets.presets.forEach { preset ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.horizontalGradient(listOf(preset.startColor, preset.endColor)))
                                .clickable { viewModel.setTheme(preset.startColor, preset.endColor) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(text = preset.name, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Color Intensity / Weight:", color = startColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(ColorIntensity.LIGHT, ColorIntensity.HEAVY).forEach { item ->
                        val isSelected = viewModel.colorIntensity.value == item
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) startColor else Color(0x22FFFFFF))
                                .clickable { viewModel.setIntensity(item) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.displayName,
                                color = if (isSelected) Color.Black else NovaTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
