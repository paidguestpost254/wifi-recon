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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ai.recon.wifi.net.AccessPoint
import ai.recon.wifi.net.WifiScanner
import ai.recon.wifi.ui.components.HexCard
import ai.recon.wifi.ui.components.RadarPulse
import ai.recon.wifi.ui.components.ScanLineOverlay
import ai.recon.wifi.ui.components.SignalMeter
import ai.recon.wifi.ui.theme.AlertRed
import ai.recon.wifi.ui.theme.BodyMono
import ai.recon.wifi.ui.theme.CardShape
import ai.recon.wifi.ui.theme.DataValue
import ai.recon.wifi.ui.theme.DisplayTitle
import ai.recon.wifi.ui.theme.GridLine
import ai.recon.wifi.ui.theme.MatrixGreen
import ai.recon.wifi.ui.theme.SectionLabel
import ai.recon.wifi.ui.theme.TextMuted
import ai.recon.wifi.ui.theme.TextSecondary
import ai.recon.wifi.ui.theme.VoidBlack
import ai.recon.wifi.ui.theme.VoidElevated
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RadarScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scanner = remember { WifiScanner(context) }
    val aps = remember { mutableStateListOf<AccessPoint>() }
    var scanning by remember { mutableStateOf(true) }
    var job by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        val scope = CoroutineScope(Dispatchers.Main)
        job = scope.launch {
            while (scanning) {
                aps.clear()
                aps.addAll(scanner.scan())
                delay(2500)
            }
        }
        onDispose {
            job?.cancel()
            scanning = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        ScanLineOverlay()

        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "◄ BACK", style = BodyMono.copy(color = TextMuted), modifier = Modifier.clickable(onClick = onBack))
                Text(text = "RADAR SWEEP", style = DisplayTitle.copy(fontSize = 18.sp()))
            }

            Spacer(Modifier.height(16.dp))

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                RadarPulse(active = scanning)
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "${aps.size} SIGNALS // CHANNEL MAP ACTIVE",
                style = SectionLabel,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(aps) { ap ->
                    ApRow(ap)
                }
            }
        }
    }
}

@Composable
private fun ApRow(ap: AccessPoint) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(VoidElevated)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = ap.ssid.ifBlank { "<hidden>" }, style = BodyMono.copy(color = MatrixGreen))
            SignalMeter(level = ap.bars)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${ap.bssid}  ·  ch ${ap.channel}  ·  ${ap.capabilities}  ·  ${ap.rssi} dBm",
            style = BodyMono.copy(color = TextMuted, fontSize = 11.sp())
        )
    }
}

private fun Int.sp() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)
