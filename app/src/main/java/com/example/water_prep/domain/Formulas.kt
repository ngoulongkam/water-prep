package com.example.water_prep.domain

/** All calculation constants in one place. Ported from the original app. */
object Formulas {
    const val CM_PER_FOOT = 30.48
    const val GALLONS_PER_CUBIC_FOOT = 7.47
    const val LITRES_PER_GALLON = 4.54609

    /** Enhancer ml per 40 litres of water. */
    const val LITRES_PER_ENHANCER_UNIT = 40.0
    const val ENHANCER_DAY_ONE_ML_PER_UNIT = 25.0
    const val ENHANCER_DAY_TWO_ML_PER_UNIT = 10.0
    const val ENHANCER_DAY_THREE_ML_PER_UNIT = 10.0

    /** 5ml per 40 litres = 0.125ml per litre. */
    const val CONDITIONER_ML_PER_LITRE = 0.125
}
