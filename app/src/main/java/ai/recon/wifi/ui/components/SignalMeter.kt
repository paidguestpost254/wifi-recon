package ai.recon.wifi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.recon.wifi.ui.theme.AlertRed
import ai.recon.wifi.ui.theme.AmberWarn
import ai.recon.wifi.ui.theme.GridLine
import ai.recon.wifi.ui.theme.MatrixGreen

@Composable
fun SignalMeter(level: Int, bars: Int = 5, modifier: Modifier = Modifier) {
    val clamped = level.coerceIn(0, bars)
    val activeColor = when {
        clamped >= 4 -> MatrixGreen
        clamped >= 2 -> AmberWarn
        else -> AlertRed
    }

    Row(
        modifier = modifier.height(18.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        for (i in 1..bars) {
            val h = (4 + i * 3).dp
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(h)
                    .background(
                        color = if (i <= clamped) activeColor else GridLine,
                        shape = RoundedCornerShape(1.dp)
                    )
            )
        }
    }
}
