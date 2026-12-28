package com.novabuild.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novabuild.ai.data.model.ProjectItem
import com.novabuild.ai.ui.components.GlassCard
import com.novabuild.ai.ui.components.GlowGradientButton
import com.novabuild.ai.ui.theme.NovaDarkBg
import com.novabuild.ai.ui.theme.NovaGreen
import com.novabuild.ai.ui.theme.NovaTextDim
import com.novabuild.ai.ui.theme.NovaTextWhite
import com.novabuild.ai.viewmodel.NovaBuildViewModel

@Composable
fun ProjectDetailScreen(
    project: ProjectItem,
    viewModel: NovaBuildViewModel,
    onDoneLoadToBuild: () -> Unit,
    onBack: () -> Unit
) {
    val startColor = viewModel.startColor.value
    val endColor = viewModel.endColor.value
    val intensity = viewModel.colorIntensity.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NovaDarkBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = NovaTextWhite)
            }
            Text(
                text = "Project Details",
                color = NovaTextWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Column {
                Text(text = project.name, color = NovaTextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Category: ${project.category.label}", color = startColor, fontSize = 13.sp)
                Text(text = "Target Software: ${project.targetSoftware}", color = NovaTextDim, fontSize = 13.sp)
                Text(text = "Java Target: ${project.javaVersion} • Minecraft Version: ${project.mcVersion}", color = NovaTextDim, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(text = "Original Prompt", color = NovaTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        GlassCard(startColor = startColor, endColor = endColor, intensity = intensity) {
            Text(text = project.prompt, color = NovaTextWhite, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(text = "Generated Code / Manifest Summary", color = NovaTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0F172A))
                .padding(14.dp)
        ) {
            Text(
                text = project.generatedFilesSummary,
                color = NovaGreen,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Done button loads straight into BuildScreen in Update Mode
        GlowGradientButton(
            text = "Done (Load into Build Update Mode)",
            onClick = {
                viewModel.loadProjectIntoBuild(project)
                onDoneLoadToBuild()
            },
            modifier = Modifier.fillMaxWidth(),
            startColor = startColor,
            endColor = endColor,
            icon = Icons.Default.Check
        )
    }
}
