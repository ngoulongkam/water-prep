package com.example.water_prep.domain

import com.example.water_prep.domain.model.TankDimensions
import com.example.water_prep.util.format2
import org.junit.Assert.assertEquals
import org.junit.Test

class WaterPrepCalculatorTest {
    private val calculator = WaterPrepCalculator()

    @Test
    fun matchesExistingApp_100x50x40() {
        val r = calculator.calculate(TankDimensions(100, 50, 40))
        assertEquals("52.76", r.gallons.format2())
        assertEquals("239.85", r.litres.format2())
    }

    @Test
    fun dosesDeriveFromLitres() {
        val r = calculator.calculate(TankDimensions(100, 50, 40))
        assertEquals(r.litres / 40 * 25, r.dayOneMl, 1e-9)
        assertEquals(r.litres / 40 * 10, r.dayTwoMl, 1e-9)
        assertEquals(r.litres / 40 * 10, r.dayThreeMl, 1e-9)
        assertEquals(r.litres * 0.125, r.conditionerMl, 1e-9)
    }
}
