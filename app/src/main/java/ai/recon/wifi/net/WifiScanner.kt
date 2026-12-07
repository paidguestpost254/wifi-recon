package ai.recon.wifi.net

import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build
import kotlin.math.roundToInt

class WifiScanner(private val context: Context) {

    private val wifiManager: WifiManager? =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    @Suppress("DEPRECATION")
    fun scan(): List<AccessPoint> {
        val manager = wifiManager ?: return emptyList()
        if (!manager.isWifiEnabled) return emptyList()

        try {
            manager.startScan()
        } catch (_: Exception) {
        }

        val results = try {
            manager.scanResults
        } catch (_: SecurityException) {
            return emptyList()
        }

        return results.mapNotNull { r ->
            try {
                AccessPoint(
                    ssid = r.SSID ?: "",
                    bssid = r.BSSID ?: "",
                    channel = frequencyToChannel(r.frequency),
                    rssi = r.level,
                    capabilities = securityLabel(r.capabilities ?: ""),
                    bars = WifiManager.calculateSignalLevel(r.level, 5)
                )
            } catch (_: Exception) {
                null
            }
        }.sortedByDescending { it.rssi }
    }

    private fun frequencyToChannel(freq: Int): Int = when {
        freq == 2484 -> 14
        freq in 2412..2472 -> (freq - 2407) / 5
        freq in 5150..5895 -> (freq - 5000) / 5
        else -> 0
    }

    private fun securityLabel(caps: String): String = when {
        caps.contains("WPA3") -> "WPA3"
        caps.contains("WPA2") -> "WPA2"
        caps.contains("WPA") -> "WPA"
        caps.contains("WEP") -> "WEP"
        caps.contains("ESS") && !caps.contains("WPA") -> "OPEN"
        else -> "?"
    }

    fun signalPercent(rssi: Int): Int {
        val normalized = ((rssi + 100).coerceIn(0, 50) / 50.0) * 100
        return normalized.roundToInt()
    }

    fun supportedAbi(): String = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"
}
