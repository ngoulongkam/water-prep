package com.example.water_prep.domain.model

data class Reminder(
    val id: String,
    val label: String,
    val fireAtMillis: Long,
    val doseMl: Double,
)
