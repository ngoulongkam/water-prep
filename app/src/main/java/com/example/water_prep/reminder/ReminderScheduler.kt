package com.example.water_prep.reminder

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.water_prep.logic.WaterPrepResult
import java.time.Duration
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    const val TAG = "water_prep_reminder"
    const val KEY_ID = "id"
    const val KEY_LABEL = "label"
    const val KEY_ML = "ml"

    val LONDON: ZoneId = ZoneId.of("Europe/London")
    private val REMINDER_TIME: LocalTime = LocalTime.of(20, 0)

    /** 20:00 London time, [daysAhead] days after [now]'s London date. DST-safe. */
    fun fireTime(now: ZonedDateTime, daysAhead: Long): ZonedDateTime =
        now.withZoneSameInstant(LONDON).toLocalDate().plusDays(daysAhead)
            .atTime(REMINDER_TIME).atZone(LONDON)

    /** Schedules Day 2 and Day 3 reminders, replacing any existing ones. */
    fun schedule(
        context: Context,
        result: WaterPrepResult,
        now: ZonedDateTime = ZonedDateTime.now(LONDON),
    ) {
        val reminders = listOf(
            Reminder("reminder_day2", "Day 2", fireTime(now, 1).toInstant().toEpochMilli(), result.dayTwoMl),
            Reminder("reminder_day3", "Day 3", fireTime(now, 2).toInstant().toEpochMilli(), result.dayThreeMl),
        )
        val wm = WorkManager.getInstance(context)
        reminders.forEach { r ->
            val delay = Duration.between(now.toInstant(), java.time.Instant.ofEpochMilli(r.fireAtMillis))
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delay.toMillis().coerceAtLeast(0), TimeUnit.MILLISECONDS)
                .addTag(TAG)
                .setInputData(
                    Data.Builder()
                        .putString(KEY_ID, r.id)
                        .putString(KEY_LABEL, r.label)
                        .putDouble(KEY_ML, r.doseMl)
                        .build(),
                )
                .build()
            wm.enqueueUniqueWork(r.id, ExistingWorkPolicy.REPLACE, request)
        }
        ReminderStore.get(context).replaceAll(reminders)
    }

    fun clearAll(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag(TAG)
        ReminderStore.get(context).clear()
    }
}
