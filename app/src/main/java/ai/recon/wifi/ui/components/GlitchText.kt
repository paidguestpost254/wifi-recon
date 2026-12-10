package ai.recon.wifi.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
    Box(modifier = modifier) {
        Text(
            text = text,
            style = style.copy(color = AlertRed),
            modifier = Modifier.alpha(0.55f)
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
