package ai.recon.wifi.root

import java.io.DataOutputStream

object RootShell {

    fun isRootAvailable(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("/system/bin/su", "-c", "id"))
            val exitCode = process.waitFor()
            exitCode == 0
        } catch (_: Exception) {
            try {
                val process = Runtime.getRuntime().exec(arrayOf("/system/xbin/su", "-c", "id"))
                process.waitFor() == 0
            } catch (_: Exception) {
                false
            }
        }
    }

    fun execute(command: String): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("/system/bin/su"))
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
            val process = Runtime.getRuntime().exec(arrayOf("/system/bin/su"))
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
}
