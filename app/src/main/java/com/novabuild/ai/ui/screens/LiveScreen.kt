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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Terminal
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novabuild.ai.data.model.LogLevel
import com.novabuild.ai.ui.components.GlassCard
import com.novabuild.ai.ui.theme.NovaAmber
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
fun LiveScreen(viewModel: NovaBuildViewModel) {
    val context = LocalContext.current
    val startColor = viewModel.startColor.value
    val endColor = viewModel.endColor.value
    val intensity = viewModel.colorIntensity.value

    var isVerboseMode by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All") }
    val filterOptions = listOf("All", "Success", "Error", "AI Switch")

    val filteredLogs = viewModel.liveLogs.filter { entry ->
        when (selectedFilter) {
            "All" -> true
            "Success" -> entry.level == LogLevel.SUCCESS
            "Error" -> entry.level == LogLevel.ERROR
            "AI Switch" -> entry.level == LogLevel.AI_SWITCH
            else -> true
        }
    }

    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Terminal, contentDescription = null, tint = startColor)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Live Glass Console", color = NovaTextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x22FFFFFF))
                    .clickable { isVerboseMode = !isVerboseMode }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isVerboseMode) "Verbose (Full)" else "Summary View",
                    color = startColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterOptions.forEach { chip ->
                    val isSelected = selectedFilter == chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) {
                                    Brush.horizontalGradient(listOf(startColor, endColor))
                                } else {
                                    Brush.horizontalGradient(listOf(Color(0x22FFFFFF), Color(0x11FFFFFF)))
                                }
                            )
                            .clickable { selectedFilter = chip }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = chip,
                            color = if (isSelected) Color.Black else NovaTextWhite,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
            Row {
                IconButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val payload = filteredLogs.joinToString("\n") {
                        "[${timeFormat.format(Date(it.timestamp))}] [${it.level}] ${it.message}"
                    }
                    clipboard.setPrimaryClip(ClipData.newPlainText("Live Logs", payload))
                    Toast.makeText(context, "Console logs copied", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = NovaTextWhite, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { viewModel.clearLogs() }) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear", tint = NovaRed, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        GlassCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            startColor = startColor,
            endColor = endColor,
            intensity = intensity
        ) {
            if (filteredLogs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No log entries match this filter.", color = NovaTextDim, fontSize = 13.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredLogs, key = { it.id }) { entry ->
                        val levelColor = when (entry.level) {
                            LogLevel.INFO -> startColor
                            LogLevel.SUCCESS -> NovaGreen
                            LogLevel.WARNING -> NovaAmber
                            LogLevel.ERROR -> NovaRed
                            LogLevel.AI_SWITCH -> endColor
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = timeFormat.format(Date(entry.timestamp)),
                                    color = NovaTextDim,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "[${entry.level.name}]",
                                    color = levelColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                if (entry.model != null && isVerboseMode) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "(${entry.model})",
                                        color = endColor,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                            Text(
                                text = entry.message,
                                color = NovaTextWhite,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            if (isVerboseMode) {
                                Text(
                                    text = "id=${entry.id.take(8)}",
                                    color = NovaTextDim,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
