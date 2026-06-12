package com.pab.akcell.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

fun formatPrice(price: Int): String {
    val symbols = DecimalFormatSymbols(Locale.US)
    symbols.groupingSeparator = '.'
    val decimalFormat = DecimalFormat("#,###", symbols)
    return decimalFormat.format(price)
}

fun String.formatPhone(): String {
    if (this.length < 8) return this
    return this.chunked(4).joinToString(" ")
}
