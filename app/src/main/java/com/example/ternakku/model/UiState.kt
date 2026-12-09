package com.example.ternakku.model

/**
 * Representasi state UI secara reaktif untuk sinkronisasi tampilan dengan status operasi API.
 */
sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
