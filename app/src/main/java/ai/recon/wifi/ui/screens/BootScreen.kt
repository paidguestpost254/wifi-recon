package ai.recon.wifi.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.recon.wifi.ui.components.GlitchText
import ai.recon.wifi.ui.components.ScanLineOverlay
import ai.recon.wifi.ui.components.TerminalLog
import ai.recon.wifi.ui.theme.AlertRed
import ai.recon.wifi.ui.theme.BodyMono
import ai.recon.wifi.ui.theme.DisplayTitle
import ai.recon.wifi.ui.theme.MatrixGreen
import ai.recon.wifi.ui.theme.TextMuted
import ai.recon.wifi.ui.theme.VoidBlack
import kotlinx.coroutines.delay

private val bootLines = listOf(
    ">> init rf subsystem",
    ">> load 802.11 driver hooks",
    ">> probe wireless interfaces",
    "!! monitor mode unavailable (no root)",
    ">> fallback: passive scan + portal forge",
    ">> crypto engine online (pbkdf2-sha1)",
    ">> recon core ready"
)

@Composable
fun BootScreen(onReady: () -> Unit) {
    val visible = remember { mutableStateListOf<String>() }
    var index by remember { mutableStateOf(0) }
    var progress by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        for (line in bootLines) {
            delay(340)
            visible.add(line)
            index++
            progress = (index * 100) / bootLines.size
        }
        delay(520)
        onReady()
    }

    val barProgress by animateFloatAsState(
                targetValue = progress.toFloat() / 100f,
        animationSpec = tween(280),
        label = "bootbar"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        ScanLineOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            GlitchText(text = "WIFIRECON", style = DisplayTitle)
            Spacer(Modifier.height(6.dp))
            Text(text = "v1.0.0 // NON-ROOT RECON SUITE", style = BodyMono.copy(color = TextMuted))
            Spacer(Modifier.height(28.dp))

            TerminalLog(lines = visible, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(TextMuted.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barProgress)
                        .height(4.dp)
                        .background(MatrixGreen)
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "LOADING ${progress}%",
                style = BodyMono.copy(color = if (progress >= 100) MatrixGreen else AlertRed)
            )
        }
    }
}
