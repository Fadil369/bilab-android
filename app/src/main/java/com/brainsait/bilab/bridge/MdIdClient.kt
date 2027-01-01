package com.brainsait.bilab.bridge

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Live MD.ID verification against BrainSAIT PEN 61026 registry. Public fields only. */
object MdIdClient {
    private const val BASE = "https://md-id-verify.brainsait-fadil.workers.dev"

    data class Provider(val spid: String, val name: String, val oid: String, val status: String)

    fun verify(spid: String): Provider? {
        val conn = URL("$BASE/verify/$spid").openConnection() as HttpURLConnection
        conn.connectTimeout = 8000; conn.readTimeout = 8000
        if (conn.responseCode != 200) return null
        val json = JSONObject(conn.inputStream.bufferedReader().readText())
        if (!json.optBoolean("found")) return null
        return Provider(json.optString("spid"), json.optString("name_en"),
            json.optString("oid"), json.optString("verification_status"))
    }

    fun ideasCount(): Int {
        val conn = URL("$BASE/ideas").openConnection() as HttpURLConnection
        val json = JSONObject(conn.inputStream.bufferedReader().readText())
        val entries = json.optJSONArray("entries") ?: return 0
        var n = 0
        for (i in 0 until entries.length()) {
            if (entries.getJSONObject(i).optString("oid").split(".").size > 9) n++
        }
        return n
    }
}
