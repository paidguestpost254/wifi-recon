package ai.recon.wifi.crack

data class Handshake(
    val ssid: String,
    val bssid: ByteArray,
    val staMac: ByteArray,
    val anonce: ByteArray,
    val snonce: ByteArray,
    val eapol: ByteArray,
    val mic: ByteArray
)

class HandshakeParser {

    fun demoHandshake(): Handshake {
        val anonce = ByteArray(32) { (it * 7 + 3).toByte() }
        val snonce = ByteArray(32) { (it * 11 + 5).toByte() }
        val bssid = byteArrayOf(0xA4.toByte(), 0x2B.toByte(), 0x8C.toByte(), 0x11, 0x5D, 0x77)
        val sta = byteArrayOf(0x3C.toByte(), 0x5A.toByte(), 0xB4.toByte(), 0x09, 0x21, 0x66)
        val eapol = ByteArray(99) { (it + 1).toByte() }
        val mic = ByteArray(16) { (it * 3).toByte() }

        return Handshake(
            ssid = "DemoNet",
            bssid = bssid,
            staMac = sta,
            anonce = anonce,
            snonce = snonce,
            eapol = eapol,
            mic = mic
        )
    }

    fun parse(bytes: ByteArray): Handshake? {
        if (bytes.size < 128) return null
        val ssidLen = bytes[0].toInt() and 0xFF
        if (ssidLen == 0 || ssidLen > 32 || bytes.size < ssidLen + 97) return null

        val ssid = String(bytes, 1, ssidLen)
        var off = 1 + ssidLen

        val bssid = bytes.copyOfRange(off, off + 6); off += 6
        val sta = bytes.copyOfRange(off, off + 6); off += 6
        val anonce = bytes.copyOfRange(off, off + 32); off += 32
        val snonce = bytes.copyOfRange(off, off + 32); off += 32
        val mic = bytes.copyOfRange(off, off + 16); off += 16
        val eapol = bytes.copyOfRange(off, bytes.size)

        return Handshake(ssid, bssid, sta, anonce, snonce, eapol, mic)
    }
}
