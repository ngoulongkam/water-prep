package com.example.water_prep.domain

import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/** When reminders fire: 20:00 UK time. */
object ReminderSchedule {
    val LONDON: ZoneId = ZoneId.of("Europe/London")
    private val REMINDER_TIME: LocalTime = LocalTime.of(20, 0)

    /** 20:00 London time, [daysAhead] days after [now]'s London date. DST-safe. */
    fun fireTime(now: ZonedDateTime, daysAhead: Long): ZonedDateTime =
        now.withZoneSameInstant(LONDON).toLocalDate().plusDays(daysAhead)
            .atTime(REMINDER_TIME).atZone(LONDON)
}
