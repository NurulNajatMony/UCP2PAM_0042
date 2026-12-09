package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.model.Hewan
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.model.UiState
import com.example.ternakku.repository.HewanRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Hasil validasi form Tambah/Edit Katalog Hewan.
 */
data class HewanFormErrors(
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalLahirError: String? = null,
    val hargaError: String? = null,
    val statusError: String? = null
) {
    val isValid: Boolean
        get() = namaError == null &&
            jenisError == null &&
            tanggalLahirError == null &&
            hargaError == null &&
            statusError == null
}

/**
 * ViewModel untuk mengelola operasi CRUDS (Create, Read, Update, Delete, Search)
 * pada tabel Katalog Hewan menggunakan StateFlow dan UiState.
 */
class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _allHewan = MutableStateFlow<List<Hewan>>(emptyList())

    private val _hewanListState = MutableStateFlow<UiState<List<Hewan>>>(UiState.Loading)
    val hewanListState: StateFlow<UiState<List<Hewan>>> = _hewanListState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow("semua")
    val statusFilter: StateFlow<String> = _statusFilter.asStateFlow()

    // Daftar hewan hasil kombinasi Search kata kunci & filter status secara reaktif
    val filteredHewanList: StateFlow<List<Hewan>> = combine(
        _allHewan,
        _searchQuery,
        _statusFilter
    ) { list, query, status ->
        val keyword = query.trim().lowercase()
        list.filter { hewan ->
            val hewanStatus = hewan.status ?: "tersedia"
            val matchesStatus = status == "semua" || hewanStatus.equals(status, ignoreCase = true)
            val matchesQuery = keyword.isEmpty() ||
                hewan.nama.lowercase().contains(keyword) ||
                hewan.jenis.lowercase().contains(keyword) ||
                hewanStatus.lowercase().contains(keyword) ||
                (hewan.tanggalLahir?.lowercase()?.contains(keyword) == true) ||
                hewan.id.toString().contains(keyword)
            matchesStatus && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _detailState = MutableStateFlow<UiState<Hewan>>(UiState.Idle)
    val detailState: StateFlow<UiState<Hewan>> = _detailState.asStateFlow()

    private val _formSubmitState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val formSubmitState: StateFlow<UiState<String>> = _formSubmitState.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    private val _snackbarChannel = Channel<String>(Channel.BUFFERED)
    val snackbarEvent: Flow<String> = _snackbarChannel.receiveAsFlow()

    /**
     * READ: Mengambil seluruh data Katalog Hewan dari server (`GET /api/v1/hewan`).
     */
    fun loadHewanList(showLoading: Boolean = true) {
        viewModelScope.launch {
            if (showLoading) {
                _hewanListState.value = UiState.Loading
            }
            val result = hewanRepository.getAllHewan()
            result.fold(
                onSuccess = { data ->
                    _allHewan.value = data
                    _hewanListState.value = UiState.Success(data)
                },
                onFailure = { error ->
                    val message = error.message ?: "Gagal memuat data katalog hewan"
                    _hewanListState.value = UiState.Error(message)
                    _snackbarChannel.send(message)
                }
            )
        }
    }

    /**
     * SEARCH: Mengubah kata kunci pencarian hewan secara real-time.
     */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStatusFilterChange(status: String) {
        _statusFilter.value = status
    }

    /**
     * READ BY ID: Mengambil detail satu hewan untuk halaman Edit (`GET /api/v1/hewan/{id}`).
     */
    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            val result = hewanRepository.getHewanById(id)
            result.fold(
                onSuccess = { hewan ->
                    _detailState.value = UiState.Success(hewan)
                },
                onFailure = { error ->
                    val message = error.message ?: "Gagal memuat detail hewan"
                    _detailState.value = UiState.Error(message)
                    _snackbarChannel.send(message)
                }
            )
        }
    }

    /**
     * Validasi komprehensif seluruh field form Katalog Hewan sesuai skema Sequelize & express-validator.
     */
    fun validateHewanForm(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ): HewanFormErrors {
        val trimmedNama = nama.trim()
        val trimmedJenis = jenis.trim()
        val trimmedTanggal = tanggalLahir.trim()
        val trimmedHarga = hargaText.trim()
        val normalizedStatus = status.trim().lowercase()

        val namaErr = when {
            trimmedNama.isEmpty() -> "Nama hewan tidak boleh kosong"
            trimmedNama.length < 2 -> "Nama hewan minimal 2 karakter"
            else -> null
        }

        val jenisErr = when {
            trimmedJenis.isEmpty() -> "Jenis hewan tidak boleh kosong"
            else -> null
        }

        val tanggalErr = when {
            trimmedTanggal.isEmpty() -> "Tanggal lahir wajib diisi (YYYY-MM-DD)"
            !isValidIsoDate(trimmedTanggal) -> "Format tanggal harus YYYY-MM-DD yang valid (contoh: 2024-05-20)"
            else -> null
        }

        val parsedHarga = trimmedHarga.toLongOrNull()
        val hargaErr = when {
            trimmedHarga.isEmpty() -> "Harga hewan wajib diisi"
            parsedHarga == null -> "Harga harus berupa angka bulat tanpa titik/koma"
            parsedHarga <= 0L -> "Harga harus lebih besar dari Rp 0"
            parsedHarga > Int.MAX_VALUE -> "Nominal harga melebihi batas maksimum (2.147.483.647)"
            else -> null
        }

        val statusErr = when {
            normalizedStatus !in listOf("tersedia", "terjual") ->
                "Status harus dipilih antara 'tersedia' atau 'terjual'"
            else -> null
        }

        return HewanFormErrors(
            namaError = namaErr,
            jenisError = jenisErr,
            tanggalLahirError = tanggalErr,
            hargaError = hargaErr,
            statusError = statusErr
        )
    }

    private fun isValidIsoDate(value: String): Boolean {
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(value)) return false
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            sdf.parse(value) != null
        } catch (_: Exception) {
            false
        }
    }

    /**
     * CREATE: Menambahkan data hewan baru ke server (`POST /api/v1/hewan`).
     */
    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validation = validateHewanForm(nama, jenis, tanggalLahir, hargaText, status)
        if (!validation.isValid) {
            val firstErr = listOfNotNull(
                validation.namaError,
                validation.jenisError,
                validation.tanggalLahirError,
                validation.hargaError,
                validation.statusError
            ).firstOrNull() ?: "Mohon periksa kembali input Anda"
            _formSubmitState.value = UiState.Error(firstErr)
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim(),
            harga = hargaText.trim().toInt(),
            status = status.trim().lowercase()
        )

        viewModelScope.launch {
            _formSubmitState.value = UiState.Loading
            val result = hewanRepository.createHewan(request)
            result.fold(
                onSuccess = {
                    val msg = "Data hewan \"${request.nama}\" berhasil ditambahkan!"
                    _formSubmitState.value = UiState.Success(msg)
                    _snackbarChannel.send(msg)
                    loadHewanList(showLoading = false)
                },
                onFailure = { error ->
                    val msg = error.message ?: "Gagal menambahkan data hewan"
                    _formSubmitState.value = UiState.Error(msg)
                }
            )
        }
    }

    /**
     * UPDATE: Memperbarui data hewan berdasarkan ID (`PUT /api/v1/hewan/{id}`).
     */
    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validation = validateHewanForm(nama, jenis, tanggalLahir, hargaText, status)
        if (!validation.isValid) {
            val firstErr = listOfNotNull(
                validation.namaError,
                validation.jenisError,
                validation.tanggalLahirError,
                validation.hargaError,
                validation.statusError
            ).firstOrNull() ?: "Mohon periksa kembali input Anda"
            _formSubmitState.value = UiState.Error(firstErr)
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim(),
            harga = hargaText.trim().toInt(),
            status = status.trim().lowercase()
        )

        viewModelScope.launch {
            _formSubmitState.value = UiState.Loading
            val result = hewanRepository.updateHewan(id, request)
            result.fold(
                onSuccess = {
                    val msg = "Data hewan \"${request.nama}\" berhasil diperbarui!"
                    _formSubmitState.value = UiState.Success(msg)
                    _snackbarChannel.send(msg)
                    loadHewanList(showLoading = false)
                },
                onFailure = { error ->
                    val msg = error.message ?: "Gagal memperbarui data hewan"
                    _formSubmitState.value = UiState.Error(msg)
                }
            )
        }
    }

    /**
     * DELETE: Menghapus data hewan setelah konfirmasi dialog (`DELETE /api/v1/hewan/{id}`).
     */
    fun deleteHewan(hewan: Hewan) {
        viewModelScope.launch {
            _isDeleting.value = true
            val result = hewanRepository.deleteHewan(hewan.id)
            _isDeleting.value = false
            result.fold(
                onSuccess = {
                    _snackbarChannel.send("Data \"${hewan.nama}\" berhasil dihapus.")
                    loadHewanList(showLoading = false)
                },
                onFailure = { error ->
                    val msg = error.message ?: "Gagal menghapus data hewan"
                    _snackbarChannel.send(msg)
                }
            )
        }
    }

    fun resetFormState() {
        _formSubmitState.value = UiState.Idle
        _detailState.value = UiState.Idle
    }
}
