package com.example.ternakku.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.model.LoginResponse
import com.example.ternakku.model.RegisterResponse
import com.example.ternakku.model.UiState
import com.example.ternakku.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Representasi status sesi autentikasi aplikasi pada level navigasi utama.
 */
sealed interface SessionState {
    data object Loading : SessionState
    data object Authenticated : SessionState
    data object Unauthenticated : SessionState
}

/**
 * ViewModel untuk mengelola halaman Login, Register, validasi kredensial,
 * serta pemantauan status sesi JWT secara real-time.
 */
class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = authRepository.tokenFlow
        .map { token ->
            if (!token.isNullOrBlank()) SessionState.Authenticated else SessionState.Unauthenticated
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SessionState.Loading
        )

    val currentUsername: StateFlow<String> = authRepository.usernameFlow
        .map { it ?: "Peternak" }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = "Peternak"
        )

    private val _loginState = MutableStateFlow<UiState<LoginResponse>>(UiState.Idle)
    val loginState: StateFlow<UiState<LoginResponse>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<RegisterResponse>>(UiState.Idle)
    val registerState: StateFlow<UiState<RegisterResponse>> = _registerState.asStateFlow()

    private val _snackbarChannel = Channel<String>(Channel.BUFFERED)
    val snackbarEvent: Flow<String> = _snackbarChannel.receiveAsFlow()

    init {
        // Dengarkan event kedaluwarsa token (401/403) dari AuthInterceptor
        viewModelScope.launch {
            authRepository.sessionExpiredEvent.collect { reason ->
                _loginState.value = UiState.Idle
                _snackbarChannel.send(reason)
            }
        }
    }

    /**
     * Validasi form Login sebelum dikirim ke endpoint POST /api/v1/auth/login.
     */
    fun validateLoginInput(email: String, password: String): Pair<String?, String?> {
        val trimmedEmail = email.trim()
        val emailError = when {
            trimmedEmail.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Format email tidak valid"
            else -> null
        }
        val passwordError = when {
            password.isBlank() -> "Password wajib diisi"
            else -> null
        }
        return emailError to passwordError
    }

    fun login(email: String, password: String) {
        val (emailErr, passErr) = validateLoginInput(email, password)
        if (emailErr != null || passErr != null) {
            _loginState.value = UiState.Error(emailErr ?: passErr ?: "Input tidak valid")
            return
        }

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            val result = authRepository.login(email.trim(), password)
            result.fold(
                onSuccess = { response ->
                    _loginState.value = UiState.Success(response)
                },
                onFailure = { error ->
                    val message = error.message ?: "Gagal melakukan login"
                    _loginState.value = UiState.Error(message)
                    _snackbarChannel.send(message)
                }
            )
        }
    }

    /**
     * Validasi form Register sesuai aturan express-validator di backend ternak-be:
     * - Username minimal 3 karakter dan tanpa spasi
     * - Email format valid
     * - Password minimal 8 karakter
     */
    fun validateRegisterInput(
        username: String,
        email: String,
        password: String
    ): Triple<String?, String?, String?> {
        val trimmedUsername = username.trim()
        val trimmedEmail = email.trim()

        val usernameError = when {
            trimmedUsername.isEmpty() -> "Username wajib diisi"
            trimmedUsername.length < 3 -> "Username minimal 3 karakter"
            trimmedUsername.contains(Regex("\\s")) -> "Username tidak boleh mengandung spasi"
            else -> null
        }
        val emailError = when {
            trimmedEmail.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Format email tidak valid"
            else -> null
        }
        val passwordError = when {
            password.isEmpty() -> "Password wajib diisi"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        return Triple(usernameError, emailError, passwordError)
    }

    fun register(username: String, email: String, password: String) {
        val (userErr, emailErr, passErr) = validateRegisterInput(username, email, password)
        if (userErr != null || emailErr != null || passErr != null) {
            _registerState.value = UiState.Error(userErr ?: emailErr ?: passErr ?: "Input tidak valid")
            return
        }

        viewModelScope.launch {
            _registerState.value = UiState.Loading
            val result = authRepository.register(username.trim(), email.trim(), password)
            result.fold(
                onSuccess = { response ->
                    _registerState.value = UiState.Success(response)
                },
                onFailure = { error ->
                    val message = error.message ?: "Registrasi gagal"
                    _registerState.value = UiState.Error(message)
                    _snackbarChannel.send(message)
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _loginState.value = UiState.Idle
            _snackbarChannel.send("Anda telah berhasil keluar.")
        }
    }

    fun resetLoginState() {
        _loginState.value = UiState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = UiState.Idle
    }
}
