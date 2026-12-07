package ai.recon.wifi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ai.recon.wifi.ui.theme.CardShape
import ai.recon.wifi.ui.theme.GridLine
import ai.recon.wifi.ui.theme.SectionLabel
import ai.recon.wifi.ui.theme.VoidElevated

@Composable
fun HexCard(
    label: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(VoidElevated)
            .border(
                BorderStroke(1.dp, if (accent) ai.recon.wifi.ui.theme.MatrixGreen else GridLine),
                CardShape
            )
            .padding(14.dp)
    ) {
        Text(text = "[ $label ]", style = SectionLabel)
        Column(modifier = Modifier.padding(top = 10.dp), content = content)
    }
}
