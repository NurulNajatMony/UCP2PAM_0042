package com.example.ternakku.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Konfigurasi klien Retrofit2 dan OkHttp3.
 * Menggunakan host `10.0.2.2` untuk mengakses localhost komputer dari Android Emulator
 * pada port `3000` (sesuai konfigurasi PORT=3000 di file .env backend ternak-be).
 */
object ApiConfig {

    // Sesuaikan PORT jika konfigurasi .env backend diubah (default ternak-be: 3000)
    const val BASE_URL = "http://10.0.2.2:3000/"

    fun createApiService(tokenManager: TokenManager): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
