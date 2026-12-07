package ai.recon.wifi.net

data class AccessPoint(
    val ssid: String,
    val bssid: String,
    val channel: Int,
    val rssi: Int,
    val capabilities: String,
    val bars: Int
)
