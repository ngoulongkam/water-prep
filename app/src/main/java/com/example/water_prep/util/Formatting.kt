package com.example.water_prep.util

import java.util.Locale

fun Double.format2(): String = String.format(Locale.UK, "%.2f", this)
