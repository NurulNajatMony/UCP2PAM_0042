package com.example.ternakku.network

import com.example.ternakku.model.DeleteHewanResponse
import com.example.ternakku.model.HewanListResponse
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.model.HewanSingleResponse
import com.example.ternakku.model.LoginRequest
import com.example.ternakku.model.LoginResponse
import com.example.ternakku.model.RegisterRequest
import com.example.ternakku.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Definisi seluruh endpoint RESTful API TernakKU sesuai routing backend Express (`/api/v1/...`).
 */
interface ApiService {

    // ==================== AUTH ENDPOINTS (Tabel User / Account) ====================

    @POST("api/v1/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/v1/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    // ==================== KATALOG HEWAN ENDPOINTS (Protected by JWT) ====================

    @GET("api/v1/hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    @GET("api/v1/hewan/{id}")
    suspend fun getHewanById(
        @Path("id") id: Int
    ): Response<HewanSingleResponse>

    @POST("api/v1/hewan")
    suspend fun createHewan(
        @Body request: HewanRequest
    ): Response<HewanSingleResponse>

    @PUT("api/v1/hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanSingleResponse>

    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteHewan(
        @Path("id") id: Int
    ): Response<DeleteHewanResponse>
}
