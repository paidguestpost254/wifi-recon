package ai.recon.wifi.root

class MonitorMode(private val iface: String = "wlan0") {

    fun enable(): String {
        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type monitor")
        RootShell.execute("ip link set $iface up")
        return RootShell.execute("iw dev $iface info")
    }

    fun disable(): String {
        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type managed")
        RootShell.execute("ip link set $iface up")
        return RootShell.execute("iw dev $iface info")
    }

    fun isMonitor(): Boolean {
        val info = RootShell.execute("iw dev $iface info")
        return info.contains("monitor", ignoreCase = true)
    }

    fun scan(): List<String> {
        enable()
        Thread.sleep(3000)
        val raw = RootShell.execute("iw dev $iface scan")
        disable()
        return raw.lines().filter { it.isNotBlank() }
    }
}
