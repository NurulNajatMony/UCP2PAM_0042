package com.example.ternakku.repository

import com.example.ternakku.model.LoginRequest
import com.example.ternakku.model.LoginResponse
import com.example.ternakku.model.RegisterRequest
import com.example.ternakku.model.RegisterResponse
import com.example.ternakku.network.ApiService
import com.example.ternakku.network.NetworkErrorParser
import com.example.ternakku.network.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.withContext

/**
 * Repository untuk mengelola autentikasi pengguna (Login, Register, Logout)
 * serta sinkronisasi token JWT ke Jetpack DataStore Preferences.
 */
class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    val tokenFlow: Flow<String?> = tokenManager.tokenFlow
    val usernameFlow: Flow<String?> = tokenManager.usernameFlow
    val emailFlow: Flow<String?> = tokenManager.emailFlow
    val sessionExpiredEvent: SharedFlow<String> = tokenManager.sessionExpiredEvent

    suspend fun login(email: String, password: String): Result<LoginResponse> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.login(
                    LoginRequest(email = email.trim(), password = password)
                )
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    tokenManager.saveSession(
                        token = body.token,
                        userId = body.user.id,
                        username = body.user.username,
                        email = email.trim()
                    )
                    Result.success(body)
                } else {
                    val errorMsg = NetworkErrorParser.parseErrorBody(
                        code = response.code(),
                        errorBody = response.errorBody()
                    )
                    Result.failure(Exception(errorMsg))
                }
            } catch (e: Exception) {
                Result.failure(Exception(NetworkErrorParser.parseThrowable(e)))
            }
        }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<RegisterResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                val errorMsg = NetworkErrorParser.parseErrorBody(
                    code = response.code(),
                    errorBody = response.errorBody()
                )
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(NetworkErrorParser.parseThrowable(e)))
        }
    }

    suspend fun logout() {
        withContext(Dispatchers.IO) {
            tokenManager.clearSession()
        }
    }
}
