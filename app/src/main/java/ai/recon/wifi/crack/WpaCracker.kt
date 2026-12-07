package ai.recon.wifi.crack

import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class WpaCracker(private val handshake: Handshake) {

    fun run(wordlist: List<String>, onAttempt: (Long) -> Unit): String? {
        var count = 0L
        for (candidate in wordlist) {
            count++
            onAttempt(count)
            if (verify(candidate)) return candidate
        }
        return null
    }

    fun verify(passphrase: String): Boolean {
        if (passphrase.length < 8) return false
        val pmk = derivePmk(passphrase, handshake.ssid.toByteArray())
        val ptk = derivePtk(pmk)
        val computedMic = computeMic(ptk)
        return constantTimeEquals(computedMic, handshake.mic)
    }

    private fun derivePmk(passphrase: String, ssid: ByteArray): ByteArray {
        val spec = PBEKeySpec(passphrase.toCharArray(), ssid, 4096, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
        return factory.generateSecret(spec).encoded
    }

    private fun derivePtk(pmk: ByteArray): ByteArray {
        val mac1 = concatBytes(
            byteArrayOf(0x50, 0x61, 0x69, 0x72, 0x77, 0x69, 0x73, 0x65),
            byteArrayOf(0x20, 0x4B, 0x43, 0x4B, 0x20, 0x4D, 0x61, 0x63),
            byteArrayOf(0x20, 0x4B, 0x43, 0x4B, 0x20, 0x4D, 0x61, 0x63),
            byteArrayOf(0x20, 0x4B, 0x43, 0x4B, 0x20, 0x4D, 0x61, 0x63)
        )
        val data = concatBytes(
            minOf(handshake.bssid, handshake.staMac),
            maxOf(handshake.bssid, handshake.staMac),
            minOf(handshake.anonce, handshake.snonce),
            maxOf(handshake.anonce, handshake.snonce)
        )
        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(pmk, "HmacSHA1"))
        val out = ByteArray(48)
        var offset = 0
        var counter = 0
        while (offset < 47) {
            mac.update(mac1)
            mac.update(byteArrayOf(0x00, 0x00, 0x00, counter.toByte()))
            mac.update(data)
            val block = mac.doFinal()
            val take = minOf(block.size, out.size - offset)
            System.arraycopy(block, 0, out, offset, take)
            offset += take
            counter++
        }
        return out
    }

    private fun computeMic(ptk: ByteArray): ByteArray {
        val kck = ptk.copyOfRange(0, 16)
        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(kck, "HmacSHA1"))
        val digest = mac.doFinal(handshake.eapol)
        return digest.copyOfRange(0, 16)
    }

    private fun concatBytes(vararg arrays: ByteArray): ByteArray {
        val total = arrays.sumOf { it.size }
        val out = ByteArray(total)
        var pos = 0
        for (a in arrays) {
            System.arraycopy(a, 0, out, pos, a.size)
            pos += a.size
        }
        return out
    }

    private fun minOf(a: ByteArray, b: ByteArray): ByteArray =
        if (compareBytes(a, b) <= 0) a else b

    private fun maxOf(a: ByteArray, b: ByteArray): ByteArray =
        if (compareBytes(a, b) >= 0) a else b

    private fun compareBytes(a: ByteArray, b: ByteArray): Int {
        val len = minOf(a.size, b.size)
        for (i in 0 until len) {
            val x = a[i].toInt() and 0xFF
            val y = b[i].toInt() and 0xFF
            if (x != y) return x - y
        }
        return a.size - b.size
    }

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].toInt() xor b[i].toInt())
        return diff == 0
    }
}

