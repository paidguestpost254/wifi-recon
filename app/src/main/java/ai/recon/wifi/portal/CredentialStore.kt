package ai.recon.wifi.portal

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Credential(val user: String, val pass: String, val at: Long)

class CredentialStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("recon_creds", Context.MODE_PRIVATE)

    @Synchronized
    fun add(user: String, pass: String) {
        val list = all().toMutableList()
        list.add(Credential(user, pass, System.currentTimeMillis()))
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().apply {
                put("u", it.user)
                put("p", it.pass)
                put("t", it.at)
            })
        }
        prefs.edit().putString("store", arr.toString()).apply()
    }

    @Synchronized
    fun all(): List<Credential> {
        val raw = prefs.getString("store", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                Credential(o.optString("u"), o.optString("p"), o.optLong("t"))
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun clear() {
        prefs.edit().remove("store").apply()
    }
}
