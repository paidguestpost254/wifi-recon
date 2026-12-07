package ai.recon.wifi.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import ai.recon.wifi.ui.theme.IceBlue
import ai.recon.wifi.ui.theme.MatrixGreen
import ai.recon.wifi.ui.theme.AlertRed

@Composable
fun GlitchText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "glitch")
    val shift by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shift"
    )

    Box(modifier = modifier) {
        Text(
            text = text,
            style = style.copy(color = AlertRed),
            modifier = Modifier.alpha(0.55f)
                .then(Modifier)
        )
        Box(modifier = Modifier.padding(start = 2.dp)) {
            Text(text = text, style = style.copy(color = IceBlue), modifier = Modifier.alpha(0.45f))
        }
        Text(
            text = text,
            style = style.copy(color = MatrixGreen)
        )
    }
}

private fun Modifier.padding(start: androidx.compose.ui.unit.Dp): Modifier =
    this.then(androidx.compose.foundation.layout.PaddingValues(start = start).let {
        androidx.compose.ui.Modifier.padding(start = start)
    })
