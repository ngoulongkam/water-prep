package com.example.water_prep.domain.model

data class WaterPrepResult(
    val gallons: Double,
    val litres: Double,
    val dayOneMl: Double,
    val dayTwoMl: Double,
    val dayThreeMl: Double,
    val conditionerMl: Double,
)
