package com.example.water_prep.logic

data class WaterPrepResult(
    val gallons: Double,
    val litres: Double,
    val dayOneMl: Double,
    val dayTwoMl: Double,
    val dayThreeMl: Double,
    val conditionerMl: Double,
)

object WaterPrepCalculator {
    fun calculate(widthCm: Int, lengthCm: Int, heightCm: Int): WaterPrepResult {
        val cubicFt = (widthCm / Formulas.CM_PER_FOOT) *
            (lengthCm / Formulas.CM_PER_FOOT) *
            (heightCm / Formulas.CM_PER_FOOT)
        val gallons = cubicFt * Formulas.GALLONS_PER_CUBIC_FOOT
        val litres = gallons * Formulas.LITRES_PER_GALLON
        val units = litres / Formulas.LITRES_PER_ENHANCER_UNIT
        return WaterPrepResult(
            gallons = gallons,
            litres = litres,
            dayOneMl = units * Formulas.ENHANCER_DAY_ONE_ML_PER_UNIT,
            dayTwoMl = units * Formulas.ENHANCER_DAY_TWO_ML_PER_UNIT,
            dayThreeMl = units * Formulas.ENHANCER_DAY_THREE_ML_PER_UNIT,
            conditionerMl = litres * Formulas.CONDITIONER_ML_PER_LITRE,
        )
    }
}

fun Double.format2(): String = String.format(java.util.Locale.UK, "%.2f", this)
