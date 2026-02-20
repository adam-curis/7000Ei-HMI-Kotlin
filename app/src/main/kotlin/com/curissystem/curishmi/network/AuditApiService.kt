package com.curissystem.curishmi.network

import android.util.Log
import com.curissystem.curishmi.model.ChamberDevice
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.time.OffsetDateTime
import java.util.concurrent.TimeUnit
import java.util.concurrent.ConcurrentLinkedQueue

private const val TAG = "AuditLog"

data class LogEntry(
    @SerializedName("Id") val id: Int = 0,
    @SerializedName("Category") val category: String = "",
    @SerializedName("Text") val text: String = "",
    @SerializedName("SerialNumber") val serialNumber: String = "",
    @SerializedName("Timestamp") val timestamp: String = OffsetDateTime.now().toString()
) {
    val entry get() = "$category: $text"
}

interface AuditRetrofitService {
    @GET("audit")
    suspend fun getLogs(): Response<List<LogEntry>>

    @POST("audit")
    suspend fun postLog(@Body log: LogEntry): Response<Unit>
}

/**
 * Mirrors C# AuditLog: queues log entries and fires-and-forgets them to the device REST API.
 */
class AuditLogService(private val chamberSN: String) {

    private var retrofitService: AuditRetrofitService? = null
    private val queue = ConcurrentLinkedQueue<LogEntry>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun setDevice(device: ChamberDevice?) {
        if (device == null || device.tcpIpAddress.isBlank()) {
            retrofitService = null
            return
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
        retrofitService = Retrofit.Builder()
            .baseUrl("http://${device.tcpIpAddress}:8091/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuditRetrofitService::class.java)
    }

    fun log(category: String, text: String, timestamp: OffsetDateTime? = null) {
        val entry = LogEntry(
            category = category,
            text = text,
            serialNumber = chamberSN,
            timestamp = (timestamp ?: OffsetDateTime.now()).toString()
        )
        queue.add(entry)
        drainQueue()
    }

    suspend fun getLogs(): List<LogEntry> =
        try { retrofitService?.getLogs()?.body() ?: emptyList() }
        catch (e: Exception) { emptyList() }

    private fun drainQueue() {
        scope.launch {
            val service = retrofitService ?: return@launch
            while (queue.isNotEmpty()) {
                val entry = queue.poll() ?: break
                try {
                    val resp = service.postLog(entry)
                    if (!resp.isSuccessful) {
                        queue.add(entry)
                        break
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to post log: ${e.message}")
                    queue.add(entry)
                    break
                }
            }
        }
    }
}
