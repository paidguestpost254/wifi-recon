package ai.recon.wifi.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ReconColorScheme = darkColorScheme(
    primary = MatrixGreen,
    onPrimary = VoidBlack,
    primaryContainer = MatrixDim,
    onPrimaryContainer = TextPrimary,
    secondary = NeonViolet,
    onSecondary = VoidBlack,
    secondaryContainer = VioletDim,
    onSecondaryContainer = TextPrimary,
    tertiary = IceBlue,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = VoidSurface,
    onSurface = TextPrimary,
    surfaceVariant = VoidElevated,
    onSurfaceVariant = TextSecondary,
    outline = GridLine,
    error = AlertRed,
    onError = VoidBlack
)

@Composable
fun WiFiReconTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = ReconColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = VoidBlack.toArgb()
            window.navigationBarColor = VoidBlack.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WiFiReconTypography,
        shapes = WiFiReconShapes,
        content = content
    )
}
