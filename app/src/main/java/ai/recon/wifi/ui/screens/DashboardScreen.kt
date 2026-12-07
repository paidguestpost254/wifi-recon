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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ai.recon.wifi.ui.components.GlitchText
import ai.recon.wifi.ui.components.HexCard
import ai.recon.wifi.ui.components.ScanLineOverlay
import ai.recon.wifi.ui.theme.ButtonShape
import ai.recon.wifi.ui.theme.DataValue
import ai.recon.wifi.ui.theme.DisplayTitle
import ai.recon.wifi.ui.theme.GridLine
import ai.recon.wifi.ui.theme.MatrixGreen
import ai.recon.wifi.ui.theme.NeonViolet
import ai.recon.wifi.ui.theme.SectionLabel
import ai.recon.wifi.ui.theme.TextMuted
import ai.recon.wifi.ui.theme.TextSecondary
import ai.recon.wifi.ui.theme.VoidBlack
import ai.recon.wifi.ui.theme.VoidElevated

@Composable
fun DashboardScreen(
    onOpenRadar: () -> Unit,
    onOpenEvilTwin: () -> Unit,
    onOpenCrackLab: () -> Unit
) {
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
                GlitchText(text = "CONSOLE", style = DisplayTitle)
                Text(text = "● LIVE", style = SectionLabel.copy(color = MatrixGreen))
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "operator: field_unit // mode: passive",
                style = ai.recon.wifi.ui.theme.BodyMono.copy(color = TextMuted)
            )

            Spacer(Modifier.height(22.dp))

            HexCard(label = "SUBSYSTEM STATUS", accent = true) {
                StatusRow("RF SCANNER", "READY", MatrixGreen)
                StatusRow("PORT MAPPER", "IDLE", TextSecondary)
                StatusRow("PORTAL FORGE", "STANDBY", NeonViolet)
                StatusRow("CRACK ENGINE", "ARMED", MatrixGreen)
            }

            Spacer(Modifier.height(16.dp))

            Text(text = "// SELECT OPERATION", style = SectionLabel)
            Spacer(Modifier.height(10.dp))

            OpTile(
                code = "01",
                title = "RADAR SWEEP",
                desc = "Enumerate nearby access points, channels, encryption",
                onClick = onOpenRadar
            )
            Spacer(Modifier.height(10.dp))
            OpTile(
                code = "02",
                title = "EVIL TWIN FORGE",
                desc = "Spin captive portal, harvest credentials",
                onClick = onOpenEvilTwin
            )
            Spacer(Modifier.height(10.dp))
            OpTile(
                code = "03",
                title = "CRACK LAB",
                desc = "Offline .cap handshake dictionary attack",
                onClick = onOpenCrackLab
            )

            Spacer(Modifier.height(24.dp))
            Text(
                text = "no root · no otg · software only",
                style = ai.recon.wifi.ui.theme.BodyMono.copy(color = TextMuted)
            )
        }
    }
}

@Composable
private fun StatusRow(name: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = name, style = ai.recon.wifi.ui.theme.BodyMono.copy(color = TextSecondary))
        Text(text = value, style = DataValue.copy(color = color, fontSize = 13.sp()))
    }
}

@Composable
private fun OpTile(code: String, title: String, desc: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ButtonShape)
            .background(VoidElevated)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = code, style = DataValue.copy(color = NeonViolet))
            Spacer(Modifier.height(0.dp))
            Text(
                text = "  $title",
                style = ai.recon.wifi.ui.theme.BodyMono.copy(color = MatrixGreen)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(text = desc, style = ai.recon.wifi.ui.theme.BodyMono.copy(color = TextMuted, fontSize = 12.sp()))
    }
}

private fun Int.sp() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)
