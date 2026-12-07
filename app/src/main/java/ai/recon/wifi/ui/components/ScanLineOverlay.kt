package ai.recon.wifi.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ai.recon.wifi.ui.theme.GlowGreen

@Composable
fun ScanLineOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "scanline")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val bandHeight = 90.dp.toPx()
        val y = progress * (size.height + bandHeight) - bandHeight

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    GlowGreen.copy(alpha = 0.06f),
                    GlowGreen.copy(alpha = 0.14f),
                    GlowGreen.copy(alpha = 0.04f),
                    Color.Transparent
                ),
                startY = y,
                endY = y + bandHeight
            ),
            topLeft = Offset(0f, y),
            size = androidx.compose.ui.geometry.Size(size.width, bandHeight)
        )

        val lineStep = 4.dp.toPx()
        var ly = 0f
        while (ly < size.height) {
            drawLine(
                color = Color(0x0AFFFFFF),
                start = Offset(0f, ly),
                end = Offset(size.width, ly),
                strokeWidth = 1f
            )
            ly += lineStep
        }
    }
}
