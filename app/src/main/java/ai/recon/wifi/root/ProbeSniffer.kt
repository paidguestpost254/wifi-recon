package ai.recon.wifi.root

class ProbeSniffer(private val iface: String = "wlan0") {

    data class ProbeEntry(
        val mac: String,
        val ssid: String,
        val timestamp: Long
    )

    fun sniff(durationSec: Int = 10): List<ProbeEntry> {
        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type monitor")
        RootShell.execute("ip link set $iface up")
        Thread.sleep(500)

        val raw = RootShell.execute(
            "timeout ${durationSec}s tcpdump -i $iface -e type mgt subtype probe-req"
        )

        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type managed")
        RootShell.execute("ip link set $iface up")

        return parseProbes(raw)
    }

    private fun parseProbes(raw: String): List<ProbeEntry> {
        val entries = mutableListOf<ProbeEntry>()
        val lines = raw.lines()

        for (line in lines) {
            val macRegex = Regex("([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}")
            val macMatch = macRegex.find(line)
            val mac = macMatch?.value ?: continue

            val ssidRegex = Regex("Probe Request \\((.+?)\\)")
            val ssidMatch = ssidRegex.find(line)
            val ssid = ssidMatch?.groupValues?.get(1) ?: "<hidden>"

            entries.add(ProbeEntry(mac, ssid, System.currentTimeMillis()))
        }

        return entries.distinctBy { it.mac }
    }
}
