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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novabuild.ai.data.model.ColorIntensity
import com.novabuild.ai.data.model.LogLevel
import com.novabuild.ai.data.model.ThemePresets
import com.novabuild.ai.data.preferences.PreferenceManager
import com.novabuild.ai.data.remote.BansosApiService
import com.novabuild.ai.ui.components.GlassCard
import com.novabuild.ai.ui.components.GlowGradientButton
import com.novabuild.ai.ui.theme.NovaDarkBg
import com.novabuild.ai.ui.theme.NovaGreen
import com.novabuild.ai.ui.theme.NovaRed
import com.novabuild.ai.ui.theme.NovaTextDim
import com.novabuild.ai.ui.theme.NovaTextWhite
import com.novabuild.ai.viewmodel.NovaBuildViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(viewModel: NovaBuildViewModel) {
    val context = LocalContext.current
    val prefs = remember(context) { PreferenceManager(context) }
    val scope = rememberCoroutineScope()

    val startColor = viewModel.startColor.value
    val endColor = viewModel.endColor.value
    val intensity = viewModel.colorIntensity.value

    var showApiKey by remember { mutableStateOf(false) }
    var showGhToken by remember { mutableStateOf(false) }

    var localKey by remember { mutableStateOf(viewModel.bansosApiKey.value) }
    var localBaseUrl by remember { mutableStateOf(viewModel.baseUrl.value) }
    var localGhToken by remember { mutableStateOf(viewModel.githubToken.value) }
    var localGhOwner by remember { mutableStateOf(viewModel.githubOwner.value) }

    val presetTimeouts = remember { listOf(5, 10, 20, 30) }
    var savedTimeoutMinutes by remember { mutableIntStateOf(prefs.requestTimeoutMinutes) }
    var isCustomTimeoutSelected by remember {
        mutableStateOf(savedTimeoutMinutes !in presetTimeouts)
    }
    var customTimeoutText by remember {
        mutableStateOf(savedTimeoutMinutes.toString())
    }
    var customTimeoutError by remember { mutableStateOf<String?>(null) }

    val apiService = remember(prefs) {
        BansosApiService(
            getBaseUrl = { prefs.baseUrl },
            getApiKey = { prefs.bansosApiKey },
            getTimeoutSeconds = { prefs.timeoutSeconds },
            getTimeoutMinutes = { prefs.requestTimeoutMinutes }
        )
    }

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

    fun saveTimeoutMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(
            PreferenceManager.MIN_REQUEST_TIMEOUT_MINUTES,
            PreferenceManager.MAX_REQUEST_TIMEOUT_MINUTES
        )
        prefs.requestTimeoutMinutes = clamped
        savedTimeoutMinutes = clamped
        customTimeoutText = clamped.toString()
        customTimeoutError = null
        val unit = if (clamped == 1) "minute" else "minutes"
        viewModel.addLog(LogLevel.INFO, "AI request timeout updated to $clamped $unit (applied immediately).")
        Toast.makeText(context, "Timeout saved: $clamped $unit", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBg)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = "Credentials & Studio Settings",
            color = NovaTextWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            startColor = startColor,
            endColor = endColor,
            intensity = intensity
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "API & GitHub Credentials",
                    color = NovaTextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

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
                                contentDescription = "Toggle API Key visibility",
                                tint = NovaTextDim
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = localBaseUrl,
                    onValueChange = { localBaseUrl = it },
                    label = { Text("Bansos Base URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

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
                                contentDescription = "Toggle GitHub Token visibility",
                                tint = NovaTextDim
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = localGhOwner,
                    onValueChange = { localGhOwner = it },
                    label = { Text("GitHub Owner / Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))

                GlowGradientButton(
                    text = "Save Credentials",
                    onClick = {
                        viewModel.saveCredentials(localKey, localBaseUrl, localGhToken, localGhOwner)
                        Toast.makeText(context, "Credentials saved", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    startColor = startColor,
                    endColor = endColor,
                    icon = Icons.Default.Save
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, startColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.saveCredentials(localKey, localBaseUrl, localGhToken, localGhOwner)
                                viewModel.bansosTestStatus.value = "Testing..."
                                scope.launch {
                                    val result = apiService.fetchModels()
                                    if (result.isSuccess) {
                                        val fetched = result.getOrNull().orEmpty()
                                        viewModel.bansosTestStatus.value = "Connected (${fetched.size} models)"
                                        viewModel.addLog(LogLevel.SUCCESS, "Bansos API verified: ${fetched.size} models reachable.")
                                    } else {
                                        val err = result.exceptionOrNull()?.message ?: "Failed"
                                        viewModel.bansosTestStatus.value = "Error: $err"
                                        viewModel.addLog(LogLevel.ERROR, "Bansos API test failed: $err")
                                    }
                                }
                            }
                            .padding(vertical = 11.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = startColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Test Bansos",
                                color = NovaTextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, endColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.saveCredentials(localKey, localBaseUrl, localGhToken, localGhOwner)
                                viewModel.githubTestStatus.value = "Testing..."
                                scope.launch {
                                    val status = withContext(Dispatchers.IO) {
                                        try {
                                            val client = OkHttpClient.Builder()
                                                .connectTimeout(15, TimeUnit.SECONDS)
                                                .readTimeout(15, TimeUnit.SECONDS)
                                                .build()
                                            val req = Request.Builder()
                                                .url("https://api.github.com/user")
                                                .header("Authorization", "Bearer ${localGhToken.trim()}")
                                                .header("Accept", "application/vnd.github+json")
                                                .build()
                                            client.newCall(req).execute().use { resp ->
                                                if (resp.isSuccessful) "Connected" else "HTTP ${resp.code}"
                                            }
                                        } catch (e: Exception) {
                                            "Error: ${e.message}"
                                        }
                                    }
                                    viewModel.githubTestStatus.value = status
                                    viewModel.addLog(
                                        if (status == "Connected") LogLevel.SUCCESS else LogLevel.ERROR,
                                        "GitHub test: $status"
                                    )
                                }
                            }
                            .padding(vertical = 11.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Test GitHub",
                            color = NovaTextWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                viewModel.bansosTestStatus.value?.let { status ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bansos: $status",
                        color = if (status.startsWith("Connected")) NovaGreen else if (status == "Testing...") NovaTextDim else NovaRed,
                        fontSize = 12.sp
                    )
                }
                viewModel.githubTestStatus.value?.let { status ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "GitHub: $status",
                        color = if (status == "Connected") NovaGreen else if (status == "Testing...") NovaTextDim else NovaRed,
                        fontSize = 12.sp
                    )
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = startColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI Request Timeout",
                        color = NovaTextWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                val activeUnit = if (savedTimeoutMinutes == 1) "minute" else "minutes"
                Text(
                    text = "Active Timeout: $savedTimeoutMinutes $activeUnit",
                    color = startColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Applied dynamically on every AI API request — no restart required.",
                    color = NovaTextDim,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetTimeouts.forEach { minutes ->
                        val isSelected = !isCustomTimeoutSelected && savedTimeoutMinutes == minutes
                        TimeoutChoiceChip(
                            label = "$minutes min",
                            selected = isSelected,
                            startColor = startColor,
                            endColor = endColor,
                            onClick = {
                                isCustomTimeoutSelected = false
                                saveTimeoutMinutes(minutes)
                            }
                        )
                    }

                    TimeoutChoiceChip(
                        label = "Custom",
                        selected = isCustomTimeoutSelected,
                        startColor = startColor,
                        endColor = endColor,
                        onClick = {
                            isCustomTimeoutSelected = true
                            customTimeoutText = savedTimeoutMinutes.toString()
                            customTimeoutError = null
                        }
                    )
                }

                if (isCustomTimeoutSelected) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = customTimeoutText,
                            onValueChange = { input ->
                                customTimeoutText = input.filter { it.isDigit() }.take(2)
                                customTimeoutError = null
                            },
                            label = { Text("Minutes (1–60)") },
                            singleLine = true,
                            isError = customTimeoutError != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp)
                        )
                        GlowGradientButton(
                            text = "Save",
                            onClick = {
                                val parsed = customTimeoutText.toIntOrNull()
                                if (parsed == null || parsed !in PreferenceManager.MIN_REQUEST_TIMEOUT_MINUTES..PreferenceManager.MAX_REQUEST_TIMEOUT_MINUTES) {
                                    customTimeoutError = "Enter 1 to 60"
                                } else {
                                    saveTimeoutMinutes(parsed)
                                }
                            },
                            startColor = startColor,
                            endColor = endColor,
                            icon = Icons.Default.Save,
                            height = 52.dp
                        )
                    }
                    customTimeoutError?.let { err ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = err,
                            color = NovaRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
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
                    text = "Automation & Feedback",
                    color = NovaTextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                SettingsToggleRow(
                    title = "Auto-Fallback Models",
                    subtitle = "Automatically switch to the next priority model on error",
                    checked = viewModel.autoFallback.value,
                    startColor = startColor,
                    onCheckedChange = {
                        viewModel.autoFallback.value = it
                        prefs.autoFallback = it
                    }
                )
                SettingsToggleRow(
                    title = "Auto-Fix CI Failures",
                    subtitle = "Attempt automated patches on GitHub workflow errors",
                    checked = viewModel.autoFixCi.value,
                    startColor = startColor,
                    onCheckedChange = {
                        viewModel.autoFixCi.value = it
                        prefs.autoFixCi = it
                    }
                )
                SettingsToggleRow(
                    title = "Haptic Feedback",
                    subtitle = "Tactile confirmation on build actions",
                    checked = viewModel.hapticsEnabled.value,
                    startColor = startColor,
                    onCheckedChange = {
                        viewModel.hapticsEnabled.value = it
                        prefs.hapticsEnabled = it
                    }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Model Priority Order",
                        color = NovaTextWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = {
                            viewModel.modelPriorityOrder.clear()
                            viewModel.modelPriorityOrder.addAll(PreferenceManager.DEFAULT_12_MODELS)
                            prefs.modelPriorityOrder = PreferenceManager.DEFAULT_12_MODELS
                            Toast.makeText(context, "Priority order reset", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset default order",
                            tint = startColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                viewModel.modelPriorityOrder.forEachIndexed { index, modelId ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x18FFFFFF))
                            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}. $modelId",
                            color = NovaTextWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(
                            onClick = {
                                if (index > 0) {
                                    val item = viewModel.modelPriorityOrder.removeAt(index)
                                    viewModel.modelPriorityOrder.add(index - 1, item)
                                    prefs.modelPriorityOrder = viewModel.modelPriorityOrder.toList()
                                }
                            },
                            enabled = index > 0,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "Move up",
                                tint = if (index > 0) startColor else Color(0x33FFFFFF),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                if (index < viewModel.modelPriorityOrder.lastIndex) {
                                    val item = viewModel.modelPriorityOrder.removeAt(index)
                                    viewModel.modelPriorityOrder.add(index + 1, item)
                                    prefs.modelPriorityOrder = viewModel.modelPriorityOrder.toList()
                                }
                            },
                            enabled = index < viewModel.modelPriorityOrder.lastIndex,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = "Move down",
                                tint = if (index < viewModel.modelPriorityOrder.lastIndex) endColor else Color(0x33FFFFFF),
                                modifier = Modifier.size(16.dp)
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
                    text = "Glass Theme Studio",
                    color = NovaTextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemePresets.presets.forEach { preset ->
                        val isSelected = startColor == preset.startColor && endColor == preset.endColor
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x1EFFFFFF))
                                .border(
                                    BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) preset.startColor else Color(0x28FFFFFF)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setTheme(preset.startColor, preset.endColor) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(preset.startColor, preset.endColor)))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = preset.name,
                                color = NovaTextWhite,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Glass Intensity",
                    color = NovaTextDim,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ColorIntensity.values().forEach { mode ->
                        val selected = intensity == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) {
                                        Brush.horizontalGradient(listOf(startColor.copy(alpha = 0.28f), endColor.copy(alpha = 0.22f)))
                                    } else {
                                        Brush.horizontalGradient(listOf(Color(0x1AFFFFFF), Color(0x12FFFFFF)))
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (selected) startColor.copy(alpha = 0.8f) else Color(0x28FFFFFF),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { viewModel.setIntensity(mode) }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.displayName,
                                color = if (selected) NovaTextWhite else NovaTextDim,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun TimeoutChoiceChip(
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
                    Brush.horizontalGradient(listOf(startColor.copy(alpha = 0.30f), endColor.copy(alpha = 0.24f)))
                } else {
                    Brush.horizontalGradient(listOf(Color(0x1AFFFFFF), Color(0x12FFFFFF)))
                }
            )
            .border(
                width = 1.dp,
                color = if (selected) startColor.copy(alpha = 0.85f) else Color(0x28FFFFFF),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            color = if (selected) NovaTextWhite else NovaTextDim,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    startColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = NovaTextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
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
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = startColor,
                uncheckedThumbColor = NovaTextDim,
                uncheckedTrackColor = Color(0x33FFFFFF)
            )
        )
    }
}
