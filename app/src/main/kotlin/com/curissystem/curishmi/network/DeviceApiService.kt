package com.curissystem.curishmi.network

import com.curissystem.curishmi.model.Chamber
import com.curissystem.curishmi.model.ServiceEntry
import com.curissystem.curishmi.model.ServiceEntrySummary
import com.curissystem.curishmi.model.UserEntry
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

/** Retrofit service for the device REST API on port 8091. */
interface DeviceApiService {

    @GET("users")
    suspend fun getUsers(): Response<List<UserEntry>>

    @GET("user")
    suspend fun getUser(@Query("userid") userId: Int): Response<UserEntry>

    @POST("user")
    suspend fun addUser(@Body user: UserEntry): Response<UserEntry>

    @PUT("user")
    suspend fun updateUser(@Query("userid") userId: Int, @Body user: UserEntry): Response<Unit>

    @DELETE("user")
    suspend fun deleteUser(@Query("userid") userId: Int): Response<Unit>

    @GET("enclosures")
    suspend fun getEnclosures(): Response<List<Map<String, Any>>>

    @GET("config")
    suspend fun getConfig(): Response<Chamber>

    @GET("jobs")
    suspend fun getJobs(): Response<List<ServiceEntry>>

    @GET("jobreports")
    suspend fun getReports(
        @Query("start") start: Int,
        @Query("count") count: Int
    ): Response<List<ServiceEntry>>

    @GET("jobssummary")
    suspend fun getJobsSummary(): Response<ServiceEntrySummary>

    @GET("jobdetail")
    suspend fun getReport(@Query("id") serviceId: Int): Response<ServiceEntry>

    @PUT("signjob")
    suspend fun signJob(
        @Query("id") serviceId: Int,
        @Body job: ServiceEntry
    ): Response<Unit>

    @PUT("config")
    suspend fun updateConfig(@Body payload: RequestBody): Response<Unit>

    companion object {
        fun create(baseUrl: String, timeoutSeconds: Long = 15): DeviceApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(timeoutSeconds, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                })
                .build()

            return Retrofit.Builder()
                .baseUrl("http://$baseUrl:8091/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(DeviceApiService::class.java)
        }
    }
}
