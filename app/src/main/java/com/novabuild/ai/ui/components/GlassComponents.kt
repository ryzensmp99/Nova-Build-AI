package com.novabuild.ai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novabuild.ai.data.model.ColorIntensity
import com.novabuild.ai.ui.theme.NovaDarkBg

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
                    colors = listOf(
                        startColor.copy(alpha = 0.28f),
                        endColor.copy(alpha = 0.18f),
                        NovaDarkBg.copy(alpha = 0.92f)
                    )
                )
            )
            .border(
                BorderStroke(
                    2.dp,
                    Brush.linearGradient(listOf(startColor, Color.White.copy(alpha = 0.6f), endColor))
                ),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.56f)) {
            val w = this.size.width
            val h = this.size.height
            val strokeWidth = w * 0.14f

            val nPath = Path().apply {
                moveTo(w * 0.18f, h * 0.85f)
                lineTo(w * 0.18f, h * 0.15f)
                lineTo(w * 0.82f, h * 0.85f)
                lineTo(w * 0.82f, h * 0.15f)
            }

            drawPath(
                path = nPath,
                brush = Brush.linearGradient(
                    colors = listOf(startColor, Color.White, endColor),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            val starPath = Path().apply {
                val cx = w * 0.5f
                val cy = h * 0.5f
                val r = w * 0.11f
                moveTo(cx, cy - r)
                lineTo(cx + r, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r, cy)
                close()
            }
            drawPath(path = starPath, color = Color.White)
        }
    }
}
