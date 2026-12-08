package com.example.water_prep.domain.repository

import com.example.water_prep.domain.model.Reminder
import com.example.water_prep.domain.model.WaterPrepResult
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    val reminders: Flow<List<Reminder>>

    /** Schedules Day 2 and Day 3 reminders at 20:00 UK time, replacing any existing ones. */
    suspend fun scheduleDayTwoAndThree(result: WaterPrepResult)
    suspend fun clearAll()
    suspend fun pruneExpired()
    suspend fun markFired(id: String)
}
