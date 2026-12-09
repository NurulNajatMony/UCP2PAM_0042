package com.example.ternakku.model

import com.google.gson.annotations.SerializedName

/**
 * Request body untuk endpoint POST /api/v1/auth/login
 */
data class LoginRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

/**
 * Request body untuk endpoint POST /api/v1/auth/register
 */
data class RegisterRequest(
    @SerializedName("username")
    val username: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

/**
 * Model data pengguna sesuai tabel Account/User pada Sequelize backend
 */
data class UserData(
    @SerializedName("id")
    val id: String,
    @SerializedName("username")
    val username: String,
    @SerializedName("email")
    val email: String? = null
)

/**
 * Response JSON dari POST /api/v1/auth/login
 * Contoh: { "message": "Login Berhasil", "token": "eyJ...", "user": { "id": "...", "username": "..." } }
 */
data class LoginResponse(
    @SerializedName("message")
    val message: String,
    @SerializedName("token")
    val token: String,
    @SerializedName("user")
    val user: UserData
)

/**
 * Response JSON dari POST /api/v1/auth/register
 * Contoh: { "message": "Registrasi Berhasil", "data": { "id": "...", "username": "...", "email": "..." } }
 */
data class RegisterResponse(
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: UserData? = null
)
