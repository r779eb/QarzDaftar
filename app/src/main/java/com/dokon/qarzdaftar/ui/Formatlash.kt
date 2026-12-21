package com.dokon.qarzdaftar.ui

import java.text.NumberFormat
import java.util.Locale

fun summaniFormatlash(summa: Double): String {
    val formatter = NumberFormat.getInstance(Locale.US)
    return formatter.format(summa.toLong()).replace(',', ' ')
}

fun summaniFormatlash(summa: Long): String = summaniFormatlash(summa.toDouble())

