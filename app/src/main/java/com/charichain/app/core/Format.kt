package com.charichain.app.core

import java.text.NumberFormat
import java.util.Locale

fun rupiah(n: Long?): String {
    val v = n ?: 0L
    val f = NumberFormat.getCurrencyInstance(Locale("in","ID"))
    return f.format(v).replace(",00", "")
}
