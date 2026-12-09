package com.example.ternakku.network

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ternakku_prefs")

/**
 * Mengelola penyimpanan token JWT dan data sesi pengguna secara lokal menggunakan
 * Jetpack DataStore Preferences, serta menyediakan sinyal global ketika sesi kedaluwarsa (401/403).
 */
class TokenManager(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val EMAIL_KEY = stringPreferencesKey("user_email")
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var cachedToken: String? = null

    @Volatile
    private var isCacheInitialized: Boolean = false

    private val _sessionExpiredEvent = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val sessionExpiredEvent: SharedFlow<String> = _sessionExpiredEvent.asSharedFlow()

    val tokenFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[TOKEN_KEY]
    }

    val usernameFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[USERNAME_KEY]
    }

    val emailFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[EMAIL_KEY]
    }

    init {
        scope.launch {
            tokenFlow.collect { token ->
                cachedToken = token
                isCacheInitialized = true
            }
        }
    }

    /**
     * Mengambil token sinkron untuk kebutuhan OkHttp Interceptor di background thread.
     */
    fun getTokenBlocking(): String? {
        if (isCacheInitialized) return cachedToken
        return runBlocking(Dispatchers.IO) {
            val token = tokenFlow.firstOrNull()
            cachedToken = token
            isCacheInitialized = true
            token
        }
    }

    /**
     * Menyimpan JWT token beserta profil pengguna setelah login berhasil.
     */
    suspend fun saveSession(token: String, userId: String, username: String, email: String) {
        cachedToken = token
        isCacheInitialized = true
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[USER_ID_KEY] = userId
            prefs[USERNAME_KEY] = username
            prefs[EMAIL_KEY] = email
        }
    }

    /**
     * Menghapus seluruh sesi (digunakan saat Logout manual maupun saat token kedaluwarsa).
     */
    suspend fun clearSession() {
        cachedToken = null
        isCacheInitialized = true
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    /**
     * Dipanggil otomatis oleh AuthInterceptor ketika API mengembalikan 401/403 (token tidak valid/kedaluwarsa).
     */
    fun notifySessionExpired(reason: String = "Sesi Anda telah berakhir atau token tidak valid. Silakan login kembali.") {
        val shouldEmit = !cachedToken.isNullOrBlank() || !isCacheInitialized
        cachedToken = null
        isCacheInitialized = true
        scope.launch {
            context.dataStore.edit { prefs ->
                prefs.clear()
            }
            if (shouldEmit) {
                _sessionExpiredEvent.tryEmit(reason)
            }
        }
    }
}
