package ai.recon.wifi.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val MonoFamily = FontFamily.Monospace

val DisplayTitle = TextStyle(
    fontFamily = MonoFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 28.sp,
    letterSpacing = 2.sp,
    color = TextPrimary
)

val SectionLabel = TextStyle(
    fontFamily = MonoFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    letterSpacing = 3.sp,
    color = MatrixGreen
)

val BodyMono = TextStyle(
    fontFamily = MonoFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    letterSpacing = 0.5.sp,
    color = TextPrimary
)

val DataValue = TextStyle(
    fontFamily = MonoFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    letterSpacing = 1.sp,
    color = MatrixGreen
)

val LogLine = TextStyle(
    fontFamily = MonoFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 11.sp,
    letterSpacing = 0.3.sp,
    color = TextSecondary
)

val WiFiReconTypography = Typography(
    headlineLarge = DisplayTitle,
    titleMedium = BodyMono,
    bodyMedium = BodyMono,
    labelSmall = SectionLabel
)
