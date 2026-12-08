package com.example.water_prep.data.repository

import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.water_prep.data.local.ReminderStorage
import com.example.water_prep.data.reminder.ReminderWorker
import com.example.water_prep.di.IoDispatcher
import com.example.water_prep.domain.ReminderSchedule
import com.example.water_prep.domain.model.Reminder
import com.example.water_prep.domain.model.WaterPrepResult
import com.example.water_prep.domain.repository.ReminderRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val storage: ReminderStorage,
    private val workManager: WorkManager,
    private val clock: Clock,
    @IoDispatcher private val io: CoroutineDispatcher,
) : ReminderRepository {

    override val reminders: Flow<List<Reminder>> = storage.reminders

    override suspend fun scheduleDayTwoAndThree(result: WaterPrepResult) = withContext(io) {
        val now = ZonedDateTime.now(clock.withZone(ReminderSchedule.LONDON))
        val list = listOf(
            Reminder("reminder_day2", "Day 2", fireMillis(now, 1), result.dayTwoMl),
            Reminder("reminder_day3", "Day 3", fireMillis(now, 2), result.dayThreeMl),
        )
        list.forEach { r ->
            val delay = Duration.between(now.toInstant(), Instant.ofEpochMilli(r.fireAtMillis))
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delay.toMillis().coerceAtLeast(0), TimeUnit.MILLISECONDS)
                .addTag(TAG)
                .setInputData(
                    Data.Builder()
                        .putString(ReminderWorker.KEY_ID, r.id)
                        .putString(ReminderWorker.KEY_LABEL, r.label)
                        .putDouble(ReminderWorker.KEY_ML, r.doseMl)
                        .build(),
                )
                .build()
            workManager.enqueueUniqueWork(r.id, ExistingWorkPolicy.REPLACE, request)
        }
        storage.replaceAll(list)
    }

    override suspend fun clearAll() = withContext(io) {
        workManager.cancelAllWorkByTag(TAG)
        storage.clear()
    }

    override suspend fun pruneExpired() = withContext(io) {
        storage.pruneExpired(clock.millis())
    }

    override suspend fun markFired(id: String) = withContext(io) {
        storage.remove(id)
    }

    private fun fireMillis(now: ZonedDateTime, daysAhead: Long) =
        ReminderSchedule.fireTime(now, daysAhead).toInstant().toEpochMilli()

    private companion object {
        const val TAG = "water_prep_reminder"
    }
}
