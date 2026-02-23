package com.curissystem.curishmi.util

import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Sends NDJSON log payloads to the debug ingest endpoint (host 10.0.2.2 from emulator).
 * Fire-and-forget; never throws. Remove after debugging.
 */
// #region agent log
object DebugAgentLog {
    private const val INGEST_URL = "http://10.0.2.2:7244/ingest/cd8ef93d-80a1-48c3-b1cd-07ed35133248"
    private val executor = Executors.newSingleThreadExecutor()

    fun log(location: String, message: String, data: Map<String, Any?>, hypothesisId: String? = null) {
        executor.execute {
            try {
                val jo = org.json.JSONObject().apply {
                    put("location", location)
                    put("message", message)
                    put("timestamp", System.currentTimeMillis())
                    hypothesisId?.let { put("hypothesisId", it) }
                    put("data", org.json.JSONObject().apply {
                        data.forEach { (k, v) ->
                            when (v) {
                                is Number -> put(k, v)
                                is String -> put(k, v)
                                null -> put(k, org.json.JSONObject.NULL)
                                else -> put(k, v.toString())
                            }
                        }
                    })
                }
                val body = jo.toString()
                val url = URL(INGEST_URL)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                conn.connectTimeout = 2000
                conn.readTimeout = 2000
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                conn.responseCode
                conn.disconnect()
            } catch (_: Exception) { }
        }
    }
}
// #endregion
