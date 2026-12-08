package com.example.water_prep.data

import com.example.water_prep.data.local.ReminderCodec
import com.example.water_prep.data.local.SubmissionCodec
import com.example.water_prep.domain.WaterPrepCalculator
import com.example.water_prep.domain.model.LastSubmission
import com.example.water_prep.domain.model.Reminder
import com.example.water_prep.domain.model.TankDimensions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CodecTest {
    @Test
    fun submissionRoundTrip() {
        val dims = TankDimensions(100, 50, 40)
        val s = LastSubmission(dims, WaterPrepCalculator().calculate(dims))
        assertEquals(s, SubmissionCodec.decode(SubmissionCodec.encode(s)))
    }

    @Test
    fun submissionEmptyOrCorruptReturnsNull() {
        assertNull(SubmissionCodec.decode(null))
        assertNull(SubmissionCodec.decode("garbage"))
        assertNull(SubmissionCodec.decode("a,b,c,d,e,f,g,h,i"))
    }

    @Test
    fun reminderRoundTrip() {
        val r = Reminder("reminder_day2", "Day 2", 123456789L, 95.94)
        assertEquals(r, ReminderCodec.decode(ReminderCodec.encode(r)))
    }

    @Test
    fun submissionStillReadsFormatSavedByEarlierVersion() {
        val old = "100,50,40,52.76,239.85,149.9,59.96,59.96,29.98"
        val s = SubmissionCodec.decode(old)!!
        assertEquals(TankDimensions(100, 50, 40), s.dimensions)
        assertEquals(239.85, s.result.litres, 1e-9)
    }
}
