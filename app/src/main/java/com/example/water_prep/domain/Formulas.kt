package com.example.water_prep.domain

/** All calculation constants in one place. */
object Formulas {
    const val CM3_PER_LITRE = 1000.0
    const val US_LITRES_PER_GALLON = 3.785411784

    // Chemical instructions: dose per 40 litres of water.
    const val LITRES_PER_DOSE_UNIT = 40.0
    const val ENHANCER_DAY_ONE_ML_PER_UNIT = 25.0
    const val ENHANCER_DAY_TWO_ML_PER_UNIT = 10.0
    const val ENHANCER_DAY_THREE_ML_PER_UNIT = 10.0
    const val CONDITIONER_ML_PER_UNIT = 5.0
}
