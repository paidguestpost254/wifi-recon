package ai.recon.wifi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ai.recon.wifi.crack.HandshakeParser
import ai.recon.wifi.crack.WpaCracker
import ai.recon.wifi.ui.components.HexCard
import ai.recon.wifi.ui.components.ScanLineOverlay
import ai.recon.wifi.ui.components.TerminalLog
import ai.recon.wifi.ui.theme.AlertRed
import ai.recon.wifi.ui.theme.BodyMono
import ai.recon.wifi.ui.theme.ButtonShape
import ai.recon.wifi.ui.theme.DataValue
import ai.recon.wifi.ui.theme.DisplayTitle
import ai.recon.wifi.ui.theme.MatrixGreen
import ai.recon.wifi.ui.theme.SectionLabel
import ai.recon.wifi.ui.theme.TextMuted
import ai.recon.wifi.ui.theme.VoidBlack
import ai.recon.wifi.ui.theme.VoidElevated
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun CrackLabScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val logs = remember { mutableStateListOf<String>() }
    var attempts by remember { mutableStateOf(0L) }
    var running by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }

    fun log(l: String) {
        logs.add(l)
        if (logs.size > 150) logs.removeAt(0)
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        ScanLineOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "◄ BACK", style = BodyMono.copy(color = TextMuted), modifier = Modifier.clickable(onClick = onBack))
                Text(text = "CRACK LAB", style = DisplayTitle.copy(fontSize = 18.sp()))
            }

            Spacer(Modifier.height(16.dp))

            HexCard(label = "ENGINE", accent = running) {
                Text(
                    text = "load a .cap/.pcap handshake captured elsewhere, then run dictionary attack against PBKDF2-SHA1.",
                    style = BodyMono.copy(color = TextMuted)
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabButton("SELECT .CAP", MatrixGreen, Modifier.weight(1f)) {
                        log("!! picker wired in MainActivity intent")
                    }
                    LabButton("RUN", if (running) AlertRed else MatrixGreen, Modifier.weight(0.6f)) {
                        if (running) return@LabButton
                        running = true
                        result = null
                        attempts = 0
                        val scope = CoroutineScope(Dispatchers.Default)
                        scope.launch {
                            val parser = HandshakeParser()
                            val hs = parser.demoHandshake()
                            val cracker = WpaCracker(hs)
                            val found = cracker.run(listOf("password", "12345678", "admin123", "letmein1", "qwerty123")) { n ->
                                attempts = n
                            }
                            result = found
                            running = false
                            if (found != null) log(">> KEY FOUND: $found") else log("!! exhausted wordlist")
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "attempts", style = SectionLabel)
                    Text(text = "$attempts", style = DataValue.copy(color = if (running) AlertRed else MatrixGreen))
                }
            }

            Spacer(Modifier.height(14.dp))

            result?.let {
                HexCard(label = "RESULT", accent = true) {
                    Text(text = "PSK → $it", style = DataValue)
                }
                Spacer(Modifier.height(14.dp))
            }

            Text(text = "// CRACK STREAM", style = SectionLabel)
            Spacer(Modifier.height(8.dp))
            TerminalLog(lines = logs, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun LabButton(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(VoidElevated, ButtonShape)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = BodyMono.copy(color = color))
    }
}
