package com.example.ternakku.ui.components

import java.text.NumberFormat
import java.util.Locale

/**
 * Memformat angka integer menjadi mata uang Rupiah (contoh: Rp 15.000.000).
 */
fun formatRupiah(amount: Int): String {
    val localeId = Locale.forLanguageTag("id-ID")
    val formatter = NumberFormat.getNumberInstance(localeId)
    return "Rp ${formatter.format(amount)}"
}
