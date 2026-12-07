package ai.recon.wifi.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress

class DnsEnumerator {

    suspend fun resolve(host: String): List<String> = withContext(Dispatchers.IO) {
        try {
            InetAddress.getAllByName(host).mapNotNull { it.hostAddress }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun reverseLookup(ip: String): String? = withContext(Dispatchers.IO) {
        try {
            InetAddress.getByName(ip).canonicalHostName.takeIf { it != ip }
        } catch (_: Exception) {
            null
        }
    }
}
