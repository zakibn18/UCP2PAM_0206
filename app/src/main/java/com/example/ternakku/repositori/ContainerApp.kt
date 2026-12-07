package com.example.ternakku.repositori

import android.app.Application
import com.example.ternakku.apiservice.ServiceApiTernak
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

interface ContainerApp {
    val repositoryTernak: RepositoryTernak
    val tokenManager: TokenManager
}

class DefaultContainerApp(application: Application) : ContainerApp {
    // 10.0.2.2 = localhost laptop dari emulator.
    // HP fisik: ganti dengan IP laptop, mis. http://192.168.1.5:3000/api/v1/
    private val baseurl = "http://10.0.2.2:3000/api/v1/"

    override val tokenManager = TokenManager(application)

    private val klien = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val token = tokenManager.getToken()
            val request = chain.request().newBuilder().apply {
                if (!token.isNullOrEmpty()) addHeader("Authorization", "Bearer $token")
            }.build()
            chain.proceed(request)
        }
        .addInterceptor(
            HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        )
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseurl)
        .client(klien)
        .addConverterFactory(
            Json {
                ignoreUnknownKeys = true
                isLenient = true
            }.asConverterFactory("application/json".toMediaType())
        )
        .build()

    private val retrofitService: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryTernak: RepositoryTernak by lazy {
        JaringanRepositoryTernak(retrofitService)
    }
}

class AplikasiTernak : Application() {
    lateinit var container: ContainerApp
    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}