package com.restu.ternakku.ui.screen

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Int): String {
    val nf = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    nf.maximumFractionDigits = 0
    return nf.format(value)
}