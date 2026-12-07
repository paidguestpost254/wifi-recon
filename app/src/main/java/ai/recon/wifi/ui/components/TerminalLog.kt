package ai.recon.wifi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ai.recon.wifi.ui.theme.AlertRed
import ai.recon.wifi.ui.theme.CardShape
import ai.recon.wifi.ui.theme.LogLine
import ai.recon.wifi.ui.theme.MatrixGreen
import ai.recon.wifi.ui.theme.TextSecondary
import ai.recon.wifi.ui.theme.VoidBlack

@Composable
fun TerminalLog(lines: List<String>, modifier: Modifier = Modifier) {
    val scroll = rememberScrollState()

    LaunchedEffect(lines.size) {
        scroll.animateScrollTo(scroll.maxValue)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp, max = 240.dp)
            .clip(CardShape)
            .background(VoidBlack)
            .verticalScroll(scroll)
            .padding(10.dp)
    ) {
        lines.forEach { line ->
            val color = when {
                line.startsWith("!!") -> AlertRed
                line.startsWith(">>") -> MatrixGreen
                else -> TextSecondary
            }
            Text(text = line, style = LogLine.copy(color = color))
        }
    }
}
