package ai.recon.wifi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ai.recon.wifi.root.RootToolsScreen
import ai.recon.wifi.ui.screens.BootScreen
import ai.recon.wifi.ui.screens.CrackLabScreen
import ai.recon.wifi.ui.screens.DashboardScreen
import ai.recon.wifi.ui.screens.EvilTwinScreen
import ai.recon.wifi.ui.screens.RadarScreen
import ai.recon.wifi.ui.theme.WiFiReconTheme

sealed interface Route {
    data object Boot : Route
    data object Dashboard : Route
    data object Radar : Route
    data object EvilTwin : Route
    data object CrackLab : Route
    data object RootTools : Route
}

@Composable
fun WifiReconApp() {
    var route by remember { mutableStateOf<Route>(Route.Boot) }

    WiFiReconTheme {
        when (route) {
            is Route.Boot -> BootScreen(onReady = { route = Route.Dashboard })
            is Route.Dashboard -> DashboardScreen(
                onOpenRadar = { route = Route.Radar },
                onOpenEvilTwin = { route = Route.EvilTwin },
                onOpenCrackLab = { route = Route.CrackLab },
                onOpenRootTools = { route = Route.RootTools }
            )
            is Route.Radar -> RadarScreen(onBack = { route = Route.Dashboard })
            is Route.EvilTwin -> EvilTwinScreen(onBack = { route = Route.Dashboard })
            is Route.CrackLab -> CrackLabScreen(onBack = { route = Route.Dashboard })
            is Route.RootTools -> RootToolsScreen(onBack = { route = Route.Dashboard })
        }
    }
}
