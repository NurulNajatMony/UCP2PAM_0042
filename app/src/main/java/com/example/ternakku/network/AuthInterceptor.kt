package com.example.ternakku.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp Interceptor untuk:
 * 1. Menyisipkan header `Authorization: Bearer <token>` secara otomatis pada setiap request API terproteksi.
 * 2. Mendeteksi respon 401 (Unauthorized) atau 403 (Token tidak valid/kedaluwarsa pada middleware backend)
 *    dan memicu redirect otomatis ke halaman Login.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val encodedPath = originalRequest.url.encodedPath
        val isAuthEndpoint = encodedPath.contains("/auth/login") || encodedPath.contains("/auth/register")

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        if (!isAuthEndpoint) {
            val token = tokenManager.getTokenBlocking()
            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
        }

        val response = chain.proceed(requestBuilder.build())

        // Jika endpoint terproteksi menolak token (401 Unauthorized atau 403 Invalid/Expired JWT pada ternak-be),
        // hapus token lokal dan arahkan pengguna kembali ke halaman Login secara otomatis.
        if (!isAuthEndpoint && (response.code == 401 || response.code == 403)) {
            tokenManager.notifySessionExpired(
                "Sesi login tidak valid atau telah kedaluwarsa (Kode ${response.code}). Silakan login kembali."
            )
        }

        return response
    }
}
