package com.example.lou_araya_macram.view.components

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

fun formatClp(amount: Int): String {
    val symbols = DecimalFormatSymbols(Locale.forLanguageTag("es-CL")).apply {
        groupingSeparator = '.'
    }
    return "$" + DecimalFormat("#,###", symbols).format(amount)
}
