package com.example.water_prep.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZonedDateTime

class ReminderScheduleTest {
    private val london = ReminderSchedule.LONDON

    @Test
    fun nextDayAt8pmLondon() {
        val now = ZonedDateTime.of(2026, 12, 8, 21, 30, 0, 0, london)
        assertEquals(
            ZonedDateTime.of(2026, 12, 9, 20, 0, 0, 0, london),
            ReminderSchedule.fireTime(now, 1),
        )
    }

    @Test
    fun staysAt8pmAcrossBstChange() {
        // UK clocks go forward on 29 Mar 2026; 28 Mar is GMT, 29/30 Mar are BST.
        val now = ZonedDateTime.of(2026, 3, 28, 10, 0, 0, 0, london)
        val t = ReminderSchedule.fireTime(now, 2)
        assertEquals(20, t.hour)
        assertEquals(30, t.dayOfMonth)
        assertEquals(3600, t.offset.totalSeconds) // BST = +01:00
    }
}
