package ai.recon.wifi.root

import androidx.compose.foundation.background
import ai.recon.wifi.ui.screens.sp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ai.recon.wifi.ui.components.*
import ai.recon.wifi.ui.theme.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun RootToolsScreen(onBack: () -> Unit) {
    val logs = remember { mutableStateListOf<String>() }
    var activeTab by remember { mutableStateOf(0) }
    var monitorActive by remember { mutableStateOf(false) }
    var capturing by remember { mutableStateOf(false) }
    var deauthRunning by remember { mutableStateOf(false) }

    fun log(line: String) {
        logs.add(line)
        if (logs.size > 200) logs.removeAt(0)
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        ScanLineOverlay()
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "◄ BACK", style = BodyMono.copy(color = TextMuted), modifier = Modifier.clickable(onClick = onBack))
                Text(text = "ROOT TOOLS", style = DisplayTitle.copy(fontSize = 18.sp()))
            }

            Spacer(Modifier.height(16.dp))

            // Tool availability check
            HexCard(label = "TOOL STATUS", accent = true) {
                ToolStatus("iw", "Monitor mode")
                ToolStatus("aircrack-ng", "Handshake crack")
                ToolStatus("reaver", "WPS brute force")
                ToolStatus("tcpdump", "Packet capture")
                ToolStatus("aireplay-ng", "Deauth attack")
                ToolStatus("busybox", "Utilities")
            }

            Spacer(Modifier.height(16.dp))

            // Tab selector
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TabChip("MONITOR", activeTab == 0) { activeTab = 0 }
                TabChip("DEAUTH", activeTab == 1) { activeTab = 1 }
                TabChip("CAPTURE", activeTab == 2) { activeTab = 2 }
                TabChip("WPS", activeTab == 3) { activeTab = 3 }
                TabChip("PROBE", activeTab == 4) { activeTab = 4 }
            }

            Spacer(Modifier.height(16.dp))

            when (activeTab) {
                0 -> MonitorTab(logs, monitorActive) { active -> monitorActive = active }
                1 -> DeauthTab(logs, deauthRunning) { running -> deauthRunning = running }
                2 -> CaptureTab(logs, capturing) { cap -> capturing = cap }
                3 -> WpsTab(logs)
                4 -> ProbeTab(logs)
            }

            Spacer(Modifier.height(16.dp))
            Text(text = "// OUTPUT", style = SectionLabel)
            Spacer(Modifier.height(8.dp))
            TerminalLog(lines = logs, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ToolStatus(tool: String, desc: String) {
    var available by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(tool) {
        available = kotlinx.coroutines.withContext(Dispatchers.IO) {
            RootShell.execute("which $tool").isNotBlank() && !RootShell.execute("which $tool").contains("not found")
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = "$tool ($desc)", style = BodyMono.copy(color = TextSecondary, fontSize = 11.sp()))
        Text(
            text = when (available) {
                true -> "✓"
                false -> "✗"
                null -> "..."
            },
            style = DataValue.copy(
                color = when (available) {
                    true -> MatrixGreen
                    false -> AlertRed
                    null -> TextMuted
                },
                fontSize = 11.sp()
            )
        )
    }
}

@Composable
private fun TabChip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (active) MatrixGreen else VoidElevated, ButtonShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = BodyMono.copy(color = if (active) VoidBlack else TextMuted, fontSize = 10.sp())
        )
    }
}

@Composable
private fun MonitorTab(logs: MutableList<String>, active: Boolean, onToggle: (Boolean) -> Unit) {
    val monitor = remember { MonitorMode() }
    var result by remember { mutableStateOf("") }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        RootButton("ENABLE MONITOR", MatrixGreen, Modifier.weight(1f)) {
            CoroutineScope(Dispatchers.IO).launch {
                logs.add(">> enabling monitor mode...")
                result = monitor.enable()
                logs.add(">> done: $result")
                onToggle(true)
            }
        }
        RootButton("DISABLE", AlertRed, Modifier.weight(1f)) {
            CoroutineScope(Dispatchers.IO).launch {
                logs.add(">> disabling monitor mode...")
                result = monitor.disable()
                logs.add(">> done: $result")
                onToggle(false)
            }
        }
    }
    if (active) {
        Spacer(Modifier.height(8.dp))
        Text(text = "STATUS: MONITOR ACTIVE", style = SectionLabel)
    }
}

@Composable
private fun DeauthTab(logs: MutableList<String>, running: Boolean, onToggle: (Boolean) -> Unit) {
    var bssid by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf("6") }

    OutlinedField("TARGET BSSID", bssid) { bssid = it }
    Spacer(Modifier.height(6.dp))
    OutlinedField("CHANNEL", channel) { channel = it }
    Spacer(Modifier.height(10.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        RootButton("DEAUTH x10", MatrixGreen, Modifier.weight(1f)) {
            CoroutineScope(Dispatchers.IO).launch {
                onToggle(true)
                logs.add(">> deauthing $bssid on ch$channel...")
                val attack = DeauthAttack()
                val res = attack.deauth(bssid, channel.toIntOrNull() ?: 6, 10)
                logs.add(">> result: $res")
                onToggle(false)
            }
        }
        RootButton("DEAUTH ∞", AlertRed, Modifier.weight(1f)) {
            CoroutineScope(Dispatchers.IO).launch {
                onToggle(true)
                logs.add(">> continuous deauth on $bssid...")
                val attack = DeauthAttack()
                val res = attack.deauthAll(bssid, channel.toIntOrNull() ?: 6, 30)
                logs.add(">> result: $res")
                onToggle(false)
            }
        }
    }
}

@Composable
private fun CaptureTab(logs: MutableList<String>, capturing: Boolean, onToggle: (Boolean) -> Unit) {
    var bssid by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf("6") }

    OutlinedField("TARGET BSSID", bssid) { bssid = it }
    Spacer(Modifier.height(6.dp))
    OutlinedField("CHANNEL", channel) { channel = it }
    Spacer(Modifier.height(10.dp))

    RootButton("START CAPTURE (30s)", MatrixGreen, Modifier.fillMaxWidth()) {
        CoroutineScope(Dispatchers.IO).launch {
            onToggle(true)
            logs.add(">> capturing handshake from $bssid ch${channel}...")
            val cap = HandshakeCapture()
            val file = cap.startCapture(bssid, channel.toIntOrNull() ?: 6)
            logs.add(">> saved: $file")
            onToggle(false)
        }
    }
}

@Composable
private fun WpsTab(logs: MutableList<String>) {
    var bssid by remember { mutableStateOf("") }
    var ssid by remember { mutableStateOf("") }

    OutlinedField("TARGET BSSID", bssid) { bssid = it }
    Spacer(Modifier.height(6.dp))
    OutlinedField("TARGET SSID", ssid) { ssid = it }
    Spacer(Modifier.height(10.dp))

    RootButton("BRUTE FORCE WPS", AmberWarn, Modifier.fillMaxWidth()) {
        CoroutineScope(Dispatchers.IO).launch {
            logs.add(">> starting WPS brute force on $bssid...")
            val wps = WpsBruteForce()
            val result = wps.bruteForcePin(bssid, ssid)
            if (result.success) {
                logs.add(">> WPS PIN FOUND: ${result.pin}")
            } else {
                logs.add(">> no PIN found (tried all)")
            }
        }
    }
}

@Composable
private fun ProbeTab(logs: MutableList<String>) {
    RootButton("SNIFF PROBES (10s)", IceBlue, Modifier.fillMaxWidth()) {
        CoroutineScope(Dispatchers.IO).launch {
            logs.add(">> sniffing probe requests...")
            val sniffer = ProbeSniffer()
            val probes = sniffer.sniff(10)
            if (probes.isEmpty()) {
                logs.add(">> no probes detected")
            } else {
                logs.add(">> found ${probes.size} devices:")
                probes.forEach { p ->
                    logs.add(">>   ${p.mac} → ${p.ssid}")
                }
            }
        }
    }
}

@Composable
private fun RootButton(text: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.background(VoidElevated, ButtonShape).clickable(onClick = onClick).padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = BodyMono.copy(color = color))
    }
}

@Composable
private fun OutlinedField(label: String, value: String, onValueChange: (String) -> Unit) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = SectionLabel) },
        singleLine = true,
        textStyle = BodyMono,
        modifier = Modifier.fillMaxWidth()
    )
}
