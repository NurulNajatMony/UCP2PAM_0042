package com.example.ternakku.network

import com.example.ternakku.model.ApiErrorResponse
import com.google.gson.Gson
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Utilitas terpusat untuk menerjemahkan exception jaringan maupun error body HTTP
 * dari backend Node.js/Express menjadi pesan bahasa Indonesia yang mudah dipahami pengguna.
 */
object NetworkErrorParser {

    private val gson = Gson()

    fun parseErrorBody(code: Int, errorBody: ResponseBody?): String {
        val rawBody = try {
            errorBody?.string()
        } catch (_: Exception) {
            null
        }

        if (!rawBody.isNullOrBlank()) {
            try {
                val parsed = gson.fromJson(rawBody, ApiErrorResponse::class.java)
                if (!parsed?.message.isNullOrBlank()) {
                    return parsed.message
                }
                val validationMessages = parsed?.errors
                    ?.mapNotNull { it.msg }
                    ?.filter { it.isNotBlank() }
                if (!validationMessages.isNullOrEmpty()) {
                    return validationMessages.joinToString(separator = "\n")
                }
            } catch (_: Exception) {
                // Abaikan jika body bukan JSON standar
            }
        }

        return when (code) {
            400 -> "Permintaan tidak valid (400). Periksa kembali data yang Anda masukkan."
            401 -> "Sesi tidak terautentikasi (401). Silakan login kembali."
            403 -> "Akses ditolak atau token telah kedaluwarsa (403). Silakan login kembali."
            404 -> "Data yang diminta tidak ditemukan di server (404)."
            500 -> "Terjadi kesalahan internal pada server backend (500)."
            503 -> "Layanan database backend sedang tidak tersedia (503)."
            else -> "Terjadi kesalahan dari server (Kode HTTP $code)."
        }
    }

    fun parseThrowable(throwable: Throwable): String {
        return when (throwable) {
            is ConnectException ->
                "Gagal terhubung ke server (${ApiConfig.BASE_URL}). Pastikan server backend Node.js sudah dijalankan."
            is SocketTimeoutException ->
                "Waktu koneksi ke server habis (Timeout). Periksa jaringan atau status backend Anda."
            is UnknownHostException ->
                "Alamat server tidak ditemukan. Periksa koneksi internet atau konfigurasi Base URL."
            is IOException ->
                "Terjadi gangguan jaringan saat menghubungi server. Periksa koneksi Anda."
            is HttpException ->
                parseErrorBody(throwable.code(), throwable.response()?.errorBody())
            else ->
                throwable.localizedMessage ?: "Terjadi kesalahan yang tidak terduga."
        }
    }
}
