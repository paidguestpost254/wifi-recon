package ai.recon.wifi.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import ai.recon.wifi.ui.theme.MatrixGreen
import ai.recon.wifi.ui.theme.VoidSurface

@Composable
fun RadarPulse(
    modifier: Modifier = Modifier,
    active: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "radar")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    Canvas(modifier = modifier.size(220.dp)) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(color = VoidSurface, radius = radius, center = center)

        for (ring in 1..4) {
            drawCircle(
                color = MatrixGreen.copy(alpha = 0.12f),
                radius = radius * ring / 4f,
                center = center,
                style = Stroke(width = 1.5f)
            )
        }

        drawLine(
            color = MatrixGreen.copy(alpha = 0.15f),
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = 1f
        )
        drawLine(
            color = MatrixGreen.copy(alpha = 0.15f),
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y + radius),
            strokeWidth = 1f
        )

        if (active) {
            val rad = Math.toRadians(sweep.toDouble())
            val ex = center.x + (radius * Math.cos(rad)).toFloat()
            val ey = center.y + (radius * Math.sin(rad)).toFloat()

            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color.Transparent, MatrixGreen.copy(alpha = 0.05f), MatrixGreen.copy(alpha = 0.45f)),
                    center = center
                ),
                startAngle = sweep - 70f,
                sweepAngle = 70f,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
            )

            drawLine(
                color = MatrixGreen,
                start = center,
                end = Offset(ex, ey),
                strokeWidth = 2.5f
            )
        }

        drawCircle(color = MatrixGreen, radius = 4f, center = center)
    }
}
