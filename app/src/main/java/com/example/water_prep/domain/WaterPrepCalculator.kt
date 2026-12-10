package com.example.water_prep.domain

import com.example.water_prep.domain.model.TankDimensions
import com.example.water_prep.domain.model.WaterPrepResult
import javax.inject.Inject

class WaterPrepCalculator @Inject constructor() {
    fun calculate(dimensions: TankDimensions): WaterPrepResult {
        val litres = dimensions.widthCm.toDouble() * dimensions.lengthCm * dimensions.heightCm /
            Formulas.CM3_PER_LITRE
        val gallons = litres / Formulas.US_LITRES_PER_GALLON
        val units = litres / Formulas.LITRES_PER_DOSE_UNIT
        return WaterPrepResult(
            gallons = gallons,
            litres = litres,
            dayOneMl = units * Formulas.ENHANCER_DAY_ONE_ML_PER_UNIT,
            dayTwoMl = units * Formulas.ENHANCER_DAY_TWO_ML_PER_UNIT,
            dayThreeMl = units * Formulas.ENHANCER_DAY_THREE_ML_PER_UNIT,
            conditionerMl = units * Formulas.CONDITIONER_ML_PER_UNIT,
        )
    }
}
