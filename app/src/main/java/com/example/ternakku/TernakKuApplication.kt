package com.example.ternakku

import android.app.Application
import android.content.Context
import com.example.ternakku.network.ApiConfig
import com.example.ternakku.network.ApiService
import com.example.ternakku.network.TokenManager
import com.example.ternakku.repository.AuthRepository
import com.example.ternakku.repository.HewanRepository

/**
 * Dependency Injection Container sederhana untuk menyediakan instance tunggal (Singleton)
 * dari TokenManager, ApiService, AuthRepository, dan HewanRepository di seluruh aplikasi.
 */
class AppContainer(context: Context) {
    val tokenManager: TokenManager by lazy {
        TokenManager(context.applicationContext)
    }

    val apiService: ApiService by lazy {
        ApiConfig.createApiService(tokenManager)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(apiService = apiService, tokenManager = tokenManager)
    }

    val hewanRepository: HewanRepository by lazy {
        HewanRepository(apiService = apiService)
    }
}

class TernakKuApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
