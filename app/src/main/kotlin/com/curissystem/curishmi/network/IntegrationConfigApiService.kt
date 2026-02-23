package com.curissystem.curishmi.network

import com.curissystem.curishmi.model.Chamber
import com.curissystem.curishmi.model.ChamberConfig
import com.curissystem.curishmi.model.ChamberRegistrationRequest
import com.curissystem.curishmi.model.LoginModel
import com.curissystem.curishmi.model.LoginResult
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface IntegrationConfigApiService {
    @POST("Login")
    suspend fun login(@Body request: LoginModel): Response<LoginResult>

    @GET("Chambers/Guid/{guid}")
    suspend fun getChamberByGuid(@Path("guid") guid: String): Response<Chamber>

    @POST("Chambers")
    suspend fun createChamber(@Body request: ChamberRegistrationRequest): Response<Chamber>

    @GET("ChamberConfigs/GetLatest")
    suspend fun getLatestChamberConfig(@Query("guid") guid: String): Response<ChamberConfig>

    companion object {
        private const val BASE_URL = "https://integrationconfigserv.azurewebsites.net/api/"

        fun create(token: String? = null): IntegrationConfigApiService {
            val authInterceptor = Interceptor { chain ->
                val req = chain.request()
                if (token.isNullOrBlank()) {
                    chain.proceed(req)
                } else {
                    chain.proceed(
                        req.newBuilder()
                            .addHeader("Authorization", "Bearer $token")
                            .build()
                    )
                }
            }

            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(authInterceptor)
                .addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                })
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(IntegrationConfigApiService::class.java)
        }
    }
}
