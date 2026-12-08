package com.example.water_prep

import com.example.water_prep.reminder.Reminder
import com.example.water_prep.reminder.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZonedDateTime

class ReminderSchedulerTest {
    private val london = ReminderScheduler.LONDON

    @Test
    fun nextDayAt8pmLondon() {
        val now = ZonedDateTime.of(2026, 12, 8, 21, 30, 0, 0, london)
        val t = ReminderScheduler.fireTime(now, 1)
        assertEquals(ZonedDateTime.of(2026, 12, 9, 20, 0, 0, 0, london), t)
    }

    @Test
    fun staysAt8pmAcrossBstChange() {
        // UK clocks go forward on 29 Mar 2026; 28 Mar is GMT, 29/30 Mar are BST.
        val now = ZonedDateTime.of(2026, 3, 28, 10, 0, 0, 0, london)
        val t = ReminderScheduler.fireTime(now, 2)
        assertEquals(20, t.hour)
        assertEquals(30, t.dayOfMonth)
        assertEquals(3600, t.offset.totalSeconds) // BST = +01:00
    }

    @Test
    fun reminderEncodeDecodeRoundTrip() {
        val r = Reminder("reminder_day2", "Day 2", 123456789L, 95.94)
        assertEquals(r, Reminder.decode(r.encode()))
    }
}
