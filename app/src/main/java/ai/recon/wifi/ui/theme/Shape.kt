package ai.recon.wifi.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val HexCornerShape = RoundedCornerShape(
    topStart = 0.dp,
    topEnd = 14.dp,
    bottomEnd = 0.dp,
    bottomStart = 14.dp
)

val CardShape = RoundedCornerShape(4.dp)
val ChipShape = RoundedCornerShape(2.dp)
val ButtonShape = RoundedCornerShape(3.dp)

val WiFiReconShapes = Shapes(
    small = ChipShape,
    medium = CardShape,
    large = HexCornerShape
)
