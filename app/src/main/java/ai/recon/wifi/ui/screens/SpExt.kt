package ai.recon.wifi.ui.screens

import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType

internal fun Int.sp(): TextUnit =
    TextUnit(this.toFloat(), TextUnitType.Sp)
