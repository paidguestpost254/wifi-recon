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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import ai.recon.wifi.portal.CaptivePortalServer
import ai.recon.wifi.portal.CredentialStore
import ai.recon.wifi.ui.components.HexCard
import ai.recon.wifi.ui.components.ScanLineOverlay
import ai.recon.wifi.ui.components.TerminalLog
import ai.recon.wifi.ui.theme.AlertRed
import ai.recon.wifi.ui.theme.BodyMono
import ai.recon.wifi.ui.theme.ButtonShape
import ai.recon.wifi.ui.theme.DisplayTitle
import ai.recon.wifi.ui.theme.GridLine
import ai.recon.wifi.ui.theme.MatrixGreen
import ai.recon.wifi.ui.theme.SectionLabel
import ai.recon.wifi.ui.theme.TextMuted
import ai.recon.wifi.ui.theme.TextPrimary
import ai.recon.wifi.ui.theme.VoidBlack
import ai.recon.wifi.ui.theme.VoidElevated

@Composable
fun EvilTwinScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember { CredentialStore(context) }
    val logs = remember { mutableStateListOf<String>() }
    var ssid by remember { mutableStateOf("Free_WiFi_Public") }
    var running by remember { mutableStateOf(false) }
    var server by remember { mutableStateOf<CaptivePortalServer?>(null) }

    fun log(line: String) {
        logs.add(line)
        if (logs.size > 200) logs.removeAt(0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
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
                Text(text = "PORTAL FORGE", style = DisplayTitle.copy(fontSize = 18.sp()))
            }

            Spacer(Modifier.height(18.dp))

            HexCard(label = "FORGE CONFIG", accent = running) {
                Text(text = "AP SSID", style = SectionLabel)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = ssid,
                    onValueChange = { ssid = it },
                    singleLine = true,
                    enabled = !running,
                    textStyle = BodyMono,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = VoidBlack,
                        unfocusedContainerColor = VoidBlack,
                        focusedIndicatorColor = MatrixGreen,
                        unfocusedIndicatorColor = GridLine,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = MatrixGreen
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionButton(
                        text = if (running) "■ STOP" else "▶ START",
                        color = if (running) AlertRed else MatrixGreen,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (running) {
                            server?.stop()
                            server = null
                            running = false
                            log("!! portal halted")
                        } else {
                            val srv = CaptivePortalServer(store) { u, p ->
                                log(">> captured $u : $p")
                            }
                            try {
                                srv.start()
                                server = srv
                                running = true
                                log(">> portal up on localhost:8080")
                                log(">> join hotspot '$ssid' then open browser")
                            } catch (e: Exception) {
                                log("!! bind failed: ${e.message}")
                            }
                        }
                    }

                    ActionButton(
                        text = "CLR LOG",
                        color = TextMuted,
                        modifier = Modifier.weight(0.6f)
                    ) { logs.clear() }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(text = "// CAPTURE STREAM", style = SectionLabel)
            Spacer(Modifier.height(8.dp))
            TerminalLog(lines = logs, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(16.dp))

            val creds = store.all()
            HexCard(label = "HARVESTED (${creds.size})") {
                if (creds.isEmpty()) {
                    Text(text = "no credentials yet", style = BodyMono.copy(color = TextMuted))
                } else {
                    creds.forEach { c ->
                        Text(text = "→ ${c.user} : ${c.pass}", style = BodyMono.copy(color = MatrixGreen))
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionButton(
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
