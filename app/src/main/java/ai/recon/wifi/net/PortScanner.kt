package ai.recon.wifi.net

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.net.InetSocketAddress
import java.net.Socket

class PortScanner {

    suspend fun scanHost(host: String, ports: List<Int>, timeoutMs: Int = 350): List<Int> =
        coroutineScope {
            ports.map { port ->
                async {
                    try {
                        Socket().use { sock ->
                            sock.connect(InetSocketAddress(host, port), timeoutMs)
                        }
                        port
                    } catch (_: Exception) {
                        null
                    }
                }
            }.awaitAll().filterNotNull().sorted()
        }

    suspend fun ping(host: String, port: Int = 443, timeoutMs: Int = 600): Boolean =
        try {
            Socket().use { it.connect(InetSocketAddress(host, port), timeoutMs) }
            true
        } catch (_: Exception) {
            false
        }

    fun commonPorts(): List<Int> = listOf(
        21, 22, 23, 53, 80, 110, 139, 143, 443, 445,
        587, 993, 995, 1433, 1521, 3306, 3389, 5432,
        5900, 6379, 8080, 8443, 9000, 27017
    )
}
