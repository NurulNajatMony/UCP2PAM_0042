package com.example.ternakku.model

import com.google.gson.annotations.SerializedName

/**
 * Model data Katalog Hewan sesuai tabel Hewan pada Sequelize backend:
 * - id: INTEGER (Primary Key, Auto Increment)
 * - nama: STRING
 * - jenis: STRING
 * - tanggal_lahir: DATEONLY (YYYY-MM-DD)
 * - harga: INTEGER
 * - status: ENUM('tersedia', 'terjual')
 */
data class Hewan(
    @SerializedName("id")
    val id: Int,
    @SerializedName("nama")
    val nama: String,
    @SerializedName("jenis")
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    @SerializedName("harga")
    val harga: Int,
    @SerializedName("status")
    val status: String? = "tersedia",
    @SerializedName("createdAt")
    val createdAt: String? = null,
    @SerializedName("updatedAt")
    val updatedAt: String? = null
)

/**
 * Request body untuk POST /api/v1/hewan dan PUT /api/v1/hewan/{id}
 */
data class HewanRequest(
    @SerializedName("nama")
    val nama: String,
    @SerializedName("jenis")
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String,
    @SerializedName("harga")
    val harga: Int,
    @SerializedName("status")
    val status: String
)

/**
 * Response daftar hewan dari GET /api/v1/hewan
 */
data class HewanListResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: List<Hewan>
)

/**
 * Response satu data hewan dari GET /api/v1/hewan/{id}, POST /api/v1/hewan, dan PUT /api/v1/hewan/{id}
 */
data class HewanSingleResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: Hewan
)

/**
 * Response penghapusan hewan dari DELETE /api/v1/hewan/{id}
 */
data class DeleteHewanResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String
)

/**
 * Model standar untuk mem-parsing pesan error JSON dari Express / express-validator
 */
data class ApiErrorResponse(
    @SerializedName("success")
    val success: Boolean? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("errors")
    val errors: List<ValidationErrorItem>? = null
)

data class ValidationErrorItem(
    @SerializedName("msg")
    val msg: String? = null,
    @SerializedName("path")
    val path: String? = null
)
