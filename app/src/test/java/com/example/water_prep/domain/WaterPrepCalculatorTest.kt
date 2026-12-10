package com.example.water_prep.domain

import com.example.water_prep.domain.model.TankDimensions
import com.example.water_prep.util.format2
import org.junit.Assert.assertEquals
import org.junit.Test

class WaterPrepCalculatorTest {
    private val calculator = WaterPrepCalculator()

    @Test
    fun litresAreTrueVolumeAndGallonsAreUs_90x45x37() {
        val r = calculator.calculate(TankDimensions(90, 45, 37))
        assertEquals("149.85", r.litres.format2())
        assertEquals("39.59", r.gallons.format2())
    }

    @Test
    fun litresAreTrueVolumeAndGallonsAreUs_100x50x40() {
        val r = calculator.calculate(TankDimensions(100, 50, 40))
        assertEquals("200.00", r.litres.format2())
        assertEquals("52.83", r.gallons.format2())
    }

    @Test
    fun dosesArePerFortyLitresOfTrueVolume_100x50x40() {
        val r = calculator.calculate(TankDimensions(100, 50, 40)) // 200 L = 5 x 40 L
        assertEquals("125.00", r.dayOneMl.format2())
        assertEquals("50.00", r.dayTwoMl.format2())
        assertEquals("50.00", r.dayThreeMl.format2())
        assertEquals("25.00", r.conditionerMl.format2())
    }

    @Test
    fun dosesArePerFortyLitresOfTrueVolume_90x45x37() {
        val r = calculator.calculate(TankDimensions(90, 45, 37))
        assertEquals("93.66", r.dayOneMl.format2())
        assertEquals("37.46", r.dayTwoMl.format2())
        assertEquals("37.46", r.dayThreeMl.format2())
        assertEquals("18.73", r.conditionerMl.format2())
    }
}
