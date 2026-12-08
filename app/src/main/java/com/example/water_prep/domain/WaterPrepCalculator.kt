package com.example.water_prep.domain

import com.example.water_prep.domain.model.TankDimensions
import com.example.water_prep.domain.model.WaterPrepResult
import javax.inject.Inject

class WaterPrepCalculator @Inject constructor() {
    fun calculate(dimensions: TankDimensions): WaterPrepResult {
        val cubicFt = (dimensions.widthCm / Formulas.CM_PER_FOOT) *
            (dimensions.lengthCm / Formulas.CM_PER_FOOT) *
            (dimensions.heightCm / Formulas.CM_PER_FOOT)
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
