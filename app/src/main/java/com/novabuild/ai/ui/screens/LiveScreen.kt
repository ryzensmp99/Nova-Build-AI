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

    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBg)
            .padding(16.dp)
    ) {
        // Header with View Toggle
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
            // Clean Summary vs Verbose Background Toggle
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
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Top Summary Glass Card
        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "ACTIVE MODEL / STATUS", color = NovaTextDim, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = viewModel.activeModel.value, color = NovaTextWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "RPM LIMIT", color = NovaTextDim, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = "20 RPM • 500M Quota", color = NovaGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Filter & Controls Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filterOptions.forEach { opt ->
                    val isOpt = selectedFilter == opt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isOpt) startColor else Color(0x18FFFFFF))
                            .clickable { selectedFilter = opt }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(text = opt, color = if (isOpt) Color.Black else NovaTextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x22FFFFFF))
                        .clickable {
                            val text = viewModel.liveLogs.joinToString("\n") { "[${timeFormat.format(Date(it.timestamp))}] [${it.level}] ${it.message}" }
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Live Logs", text))
                            Toast.makeText(context, "All logs copied", Toast.LENGTH_SHORT).show()
                        }
                        .padding(8.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = NovaTextWhite, modifier = Modifier.size(16.dp))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x22FFFFFF))
                        .clickable { viewModel.clearLogs() }
                        .padding(8.dp)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear", tint = NovaRed, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Terminal Box
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF070B14))
                .padding(12.dp)
        ) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(filteredLogs, key = { it.id }) { log ->
                    val logColor = when (log.level) {
                        LogLevel.SUCCESS -> NovaGreen
                        LogLevel.ERROR -> NovaRed
                        LogLevel.AI_SWITCH -> Color(0xFFFFB703)
                        LogLevel.WARNING -> Color(0xFFFF9100)
                        LogLevel.INFO -> NovaTextWhite
                    }
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "[${timeFormat.format(Date(log.timestamp))}] ",
                            color = NovaTextDim,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "[${log.level}] ",
                            color = logColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = log.message,
                            color = if (isVerboseMode) logColor else NovaTextWhite,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
