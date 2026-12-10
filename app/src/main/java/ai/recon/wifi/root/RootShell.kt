package ai.recon.wifi.root

import java.io.DataOutputStream

object RootShell {

    private val suPaths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/su/bin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/vendor/bin/su",
        "su"
    )

    fun isRootAvailable(): Boolean {
        for (path in suPaths) {
            try {
                val process = Runtime.getRuntime().exec(path)
                val os = DataOutputStream(process.outputStream)
                os.writeBytes("id\n")
                os.flush()
                os.writeBytes("exit\n")
                os.flush()
                val output = process.inputStream.bufferedReader().readText()
                val exitCode = process.waitFor()
                if (exitCode == 0 && output.contains("uid=0")) {
                    return true
                }
            } catch (_: Exception) {
            }
        }
        return false
    }

    fun execute(command: String): String {
        return try {
            val process = Runtime.getRuntime().exec(findSuPath())
            val os = DataOutputStream(process.outputStream)
            os.writeBytes("$command\n")
            os.flush()
            os.writeBytes("exit\n")
            os.flush()
            process.inputStream.bufferedReader().readText().trim()
        } catch (e: Exception) {
            "error: ${e.message}"
        }
    }

    fun executeBlocking(command: String): Int {
        return try {
            val process = Runtime.getRuntime().exec(findSuPath())
            val os = DataOutputStream(process.outputStream)
            os.writeBytes("$command\n")
            os.flush()
            os.writeBytes("exit\n")
            os.flush()
            process.waitFor()
        } catch (_: Exception) {
            -1
        }
    }

    private fun findSuPath(): Array<String> {
        for (path in suPaths) {
            try {
                Runtime.getRuntime().exec(arrayOf(path, "-c", "id")).waitFor()
                return arrayOf(path, "-c")
            } catch (_: Exception) {
            }
        }
        return arrayOf("su", "-c")
    }
}
