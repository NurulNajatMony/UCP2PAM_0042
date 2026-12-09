package com.example.ternakku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.model.UiState
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.viewmodel.HewanFormErrors
import com.example.ternakku.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Halaman Form Tambah Hewan (Create) & Ubah Hewan (Update).
 * Dilengkapi validasi input lengkap, DatePickerDialog format YYYY-MM-DD, preview Rupiah,
 * serta penanganan UiState (Loading, Success, Error).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HewanFormScreen(
    hewanId: Int?,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = hewanId != null
    val detailState by hewanViewModel.detailState.collectAsStateWithLifecycle()
    val formSubmitState by hewanViewModel.formSubmitState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var tanggalLahir by rememberSaveable { mutableStateOf("") }
    var hargaText by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("tersedia") }
    var isFormPopulated by rememberSaveable { mutableStateOf(false) }

    var formErrors by remember { mutableStateOf(HewanFormErrors()) }
    var showDatePicker by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            hewanViewModel.resetFormState()
        }
    }

    LaunchedEffect(hewanId) {
        if (hewanId != null) {
            hewanViewModel.loadHewanById(hewanId)
        }
    }

    // Isi otomatis field ketika data detail hewan berhasil dimuat pada mode Edit
    LaunchedEffect(detailState) {
        val current = detailState
        if (isEditMode && !isFormPopulated && current is UiState.Success) {
            nama = current.data.nama
            jenis = current.data.jenis
            tanggalLahir = current.data.tanggalLahir ?: ""
            hargaText = current.data.harga.toString()
            status = (current.data.status ?: "tersedia").lowercase()
            isFormPopulated = true
        }
    }

    // Tangani hasil submit Create / Update
    LaunchedEffect(formSubmitState) {
        when (val submit = formSubmitState) {
            is UiState.Success -> {
                hewanViewModel.resetFormState()
                onNavigateBack()
            }
            is UiState.Error -> {
                snackbarHostState.showSnackbar(submit.message)
            }
            else -> Unit
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            tanggalLahir = formatter.format(Date(millis))
                            formErrors = formErrors.copy(tanggalLahirError = null)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEditMode) "Ubah Data Hewan" else "Tambah Hewan Baru")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        if (isEditMode && detailState is UiState.Loading && !isFormPopulated) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        if (isEditMode && detailState is UiState.Error && !isFormPopulated) {
            val errMsg = (detailState as UiState.Error).message
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = errMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { hewanViewModel.loadHewanById(hewanId!!) }) {
                        Text("Muat Ulang")
                    }
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Informasi Katalog Ternak",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // 1. Nama Hewan
                    OutlinedTextField(
                        value = nama,
                        onValueChange = {
                            nama = it
                            formErrors = formErrors.copy(namaError = null)
                        },
                        label = { Text("Nama Hewan *") },
                        placeholder = { Text("Contoh: Sapi Limosin Super A1") },
                        leadingIcon = {
                            Icon(Icons.Default.Pets, contentDescription = null)
                        },
                        isError = formErrors.namaError != null,
                        supportingText = {
                            formErrors.namaError?.let {
                                Text(it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // 2. Jenis Hewan + Shortcut Chip
                    OutlinedTextField(
                        value = jenis,
                        onValueChange = {
                            jenis = it
                            formErrors = formErrors.copy(jenisError = null)
                        },
                        label = { Text("Jenis Hewan *") },
                        placeholder = { Text("Contoh: Sapi, Kambing, Domba, Ayam") },
                        leadingIcon = {
                            Icon(Icons.Default.Category, contentDescription = null)
                        },
                        isError = formErrors.jenisError != null,
                        supportingText = {
                            formErrors.jenisError?.let {
                                Text(it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam").forEach { preset ->
                            AssistChip(
                                onClick = {
                                    jenis = preset
                                    formErrors = formErrors.copy(jenisError = null)
                                },
                                label = { Text(preset) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 3. Tanggal Lahir (YYYY-MM-DD) + DatePicker
                    OutlinedTextField(
                        value = tanggalLahir,
                        onValueChange = {
                            tanggalLahir = it
                            formErrors = formErrors.copy(tanggalLahirError = null)
                        },
                        label = { Text("Tanggal Lahir (YYYY-MM-DD) *") },
                        placeholder = { Text("2024-06-15") },
                        leadingIcon = {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null)
                        },
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = "Pilih Tanggal",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        isError = formErrors.tanggalLahirError != null,
                        supportingText = {
                            if (formErrors.tanggalLahirError != null) {
                                Text(
                                    text = formErrors.tanggalLahirError!!,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Text("Ketuk ikon kalender atau ketik format YYYY-MM-DD")
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 4. Harga Hewan (Integer > 0)
                    OutlinedTextField(
                        value = hargaText,
                        onValueChange = { input ->
                            // Hanya izinkan karakter digit agar input bersih
                            hargaText = input.filter { it.isDigit() }
                            formErrors = formErrors.copy(hargaError = null)
                        },
                        label = { Text("Harga (Rupiah) *") },
                        placeholder = { Text("Contoh: 18500000") },
                        leadingIcon = {
                            Icon(Icons.Default.AttachMoney, contentDescription = null)
                        },
                        isError = formErrors.hargaError != null,
                        supportingText = {
                            val parsedHarga = hargaText.toIntOrNull()
                            when {
                                formErrors.hargaError != null -> Text(
                                    text = formErrors.hargaError!!,
                                    color = MaterialTheme.colorScheme.error
                                )
                                parsedHarga != null && parsedHarga > 0 -> Text(
                                    text = "Pratinjau: ${formatRupiah(parsedHarga)}",
                                    color = MaterialTheme.colorScheme.primary
                                )
                                else -> Text("Masukkan angka bulat tanpa titik/koma")
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 5. Status Ketersediaan (ENUM: 'tersedia', 'terjual')
                    Text(
                        text = "Status Ketersediaan *",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterChip(
                            selected = status == "tersedia",
                            onClick = { status = "tersedia" },
                            label = { Text("Tersedia") }
                        )
                        FilterChip(
                            selected = status == "terjual",
                            onClick = { status = "terjual" },
                            label = { Text("Terjual") }
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    val isSubmitting = formSubmitState is UiState.Loading

                    Button(
                        onClick = {
                            val validation = hewanViewModel.validateHewanForm(
                                nama = nama,
                                jenis = jenis,
                                tanggalLahir = tanggalLahir,
                                hargaText = hargaText,
                                status = status
                            )
                            formErrors = validation
                            if (validation.isValid) {
                                if (isEditMode) {
                                    hewanViewModel.updateHewan(
                                        id = hewanId!!,
                                        nama = nama,
                                        jenis = jenis,
                                        tanggalLahir = tanggalLahir,
                                        hargaText = hargaText,
                                        status = status
                                    )
                                } else {
                                    hewanViewModel.createHewan(
                                        nama = nama,
                                        jenis = jenis,
                                        tanggalLahir = tanggalLahir,
                                        hargaText = hargaText,
                                        status = status
                                    )
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = if (isEditMode) "Simpan Perubahan" else "Simpan Data Hewan",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
