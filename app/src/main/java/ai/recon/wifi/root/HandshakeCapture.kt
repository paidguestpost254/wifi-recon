package ai.recon.wifi.root

import java.io.File

class HandshakeCapture(
    private val iface: String = "wlan0",
    private val outputDir: String = "/sdcard/wifirecon/"
) {

    fun startCapture(bssid: String, channel: Int): String {
        ensureDir()

        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type monitor")
        RootShell.execute("ip link set $iface up")
        Thread.sleep(500)

        RootShell.execute("iw dev $iface set channel $channel")
        Thread.sleep(300)

        val outFile = "${outputDir}capture_${System.currentTimeMillis()}.pcap"

        RootShell.execute(
            "timeout 30s tcpdump -i $iface -w $outFile " +
                "type mgt subtype assoc-req or type mgt subtype reassociation-request " +
                "or port 80 " +
                "and host ${bssid.replace(":", "")}"
        )

        RootShell.execute("ip link set $iface down")
        RootShell.execute("iw dev $iface set type managed")
        RootShell.execute("ip link set $iface up")

        return if (File(outFile).exists()) outFile else "capture_failed"
    }

    fun listCaptures(): List<File> {
        val dir = File(outputDir)
        return dir.listFiles()?.filter { it.name.endsWith(".pcap") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    private fun ensureDir() {
        val dir = File(outputDir)
        if (!dir.exists()) dir.mkdirs()
    }
}
