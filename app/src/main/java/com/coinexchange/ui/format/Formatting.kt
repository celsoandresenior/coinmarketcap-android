package com.coinexchange.ui.format

import java.text.NumberFormat
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US).apply {
    maximumFractionDigits = 2
}

fun Double.asUsd(): String = currencyFormatter.format(this)

fun String.asReadableDate(): String = runCatching {
    OffsetDateTime.parse(this).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
}.getOrElse { ifBlank { "Unknown launch date" } }

