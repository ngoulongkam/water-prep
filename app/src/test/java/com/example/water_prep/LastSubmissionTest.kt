package com.example.water_prep

import com.example.water_prep.logic.WaterPrepCalculator
import com.example.water_prep.storage.LastSubmission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LastSubmissionTest {
    @Test
    fun encodeDecodeRoundTrip() {
        val s = LastSubmission(100, 50, 40, WaterPrepCalculator.calculate(100, 50, 40))
        assertEquals(s, LastSubmission.decode(s.encode()))
    }

    @Test
    fun emptyOrCorruptReturnsNull() {
        assertNull(LastSubmission.decode(null))
        assertNull(LastSubmission.decode("garbage"))
        assertNull(LastSubmission.decode("a,b,c,d,e,f,g,h,i"))
    }
}
