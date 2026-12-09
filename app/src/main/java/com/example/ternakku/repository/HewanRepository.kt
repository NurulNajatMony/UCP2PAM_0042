package com.example.ternakku.repository

import com.example.ternakku.model.Hewan
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.network.ApiService
import com.example.ternakku.network.NetworkErrorParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository untuk operasi CRUDS data Katalog Hewan yang terhubung ke endpoint `/api/v1/hewan`.
 * Seluruh pemanggilan API dibungkus dengan blok try-catch agar tahan terhadap gangguan jaringan
 * maupun respon gagal dari server.
 */
class HewanRepository(
    private val apiService: ApiService
) {

    suspend fun getAllHewan(): Result<List<Hewan>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAllHewan()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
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

    suspend fun getHewanById(id: Int): Result<Hewan> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getHewanById(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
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

    suspend fun createHewan(request: HewanRequest): Result<Hewan> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createHewan(request)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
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

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateHewan(id, request)
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    Result.success(body.data)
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

    suspend fun deleteHewan(id: Int): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteHewan(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.message)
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
}
