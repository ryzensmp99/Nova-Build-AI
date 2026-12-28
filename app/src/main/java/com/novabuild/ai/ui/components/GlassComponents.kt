package com.novabuild.ai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novabuild.ai.data.model.ColorIntensity
import com.novabuild.ai.ui.theme.NovaBorderHairline
import com.novabuild.ai.ui.theme.NovaDarkBg
import com.novabuild.ai.ui.theme.NovaTextWhite

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    startColor: Color = Color(0xFF00E5FF),
    endColor: Color = Color(0xFF7000FF),
    intensity: ColorIntensity = ColorIntensity.HEAVY,
    content: @Composable BoxScope.() -> Unit
) {
    val baseAlpha = intensity.alphaFactor
    val borderAlpha = intensity.borderFactor

    val bgBrush = Brush.linearGradient(
        colors = listOf(
            startColor.copy(alpha = baseAlpha),
            endColor.copy(alpha = baseAlpha * 0.7f),
            NovaDarkBg.copy(alpha = 0.85f)
        )
    )

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            startColor.copy(alpha = borderAlpha),
            Color.White.copy(alpha = 0.2f),
            endColor.copy(alpha = borderAlpha * 0.8f)
        )
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(bgBrush)
            .border(BorderStroke(1.dp, borderBrush), RoundedCornerShape(cornerRadius))
            .padding(16.dp),
        content = content
    )
}

@Composable
fun GlowGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    startColor: Color,
    endColor: Color,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 48.dp
) {
    val gradient = Brush.horizontalGradient(listOf(startColor, endColor))
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(if (enabled) gradient else Brush.horizontalGradient(listOf(Color.DarkGray, Color.Gray)))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun NovaMonogramLogo(
    size: Dp = 64.dp,
    startColor: Color = Color(0xFF00E5FF),
    endColor: Color = Color(0xFF7000FF)
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(startColor.copy(alpha = 0.35f), Color.Transparent)
                )
            )
            .border(1.dp, Brush.linearGradient(listOf(startColor, endColor)), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "N",
            color = NovaTextWhite,
            fontSize = (size.value * 0.45f).sp,
            fontWeight = FontWeight.Black
        )
    }
}
