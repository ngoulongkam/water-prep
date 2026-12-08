package com.example.water_prep.reminder

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class Reminder(
    val id: String,
    val label: String,
    val fireAtMillis: Long,
    val doseMl: Double,
) {
    fun encode() = "$id|$label|$fireAtMillis|$doseMl"

    companion object {
        fun decode(line: String): Reminder? {
            val p = line.split("|")
            if (p.size != 4) return null
            return try {
                Reminder(p[0], p[1], p[2].toLong(), p[3].toDouble())
            } catch (e: NumberFormatException) {
                null
            }
        }
    }
}

/** Persists scheduled reminders and exposes them as a flow for the UI. */
class ReminderStore private constructor(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("reminders", Context.MODE_PRIVATE)
    private val _reminders = MutableStateFlow(read())
    val reminders: StateFlow<List<Reminder>> = _reminders

    private fun read(): List<Reminder> =
        (prefs.getStringSet(KEY, emptySet()) ?: emptySet())
            .mapNotNull { Reminder.decode(it) }
            .sortedBy { it.fireAtMillis }

    @Synchronized
    fun replaceAll(list: List<Reminder>) {
        prefs.edit().putStringSet(KEY, list.map { it.encode() }.toSet()).apply()
        _reminders.value = list.sortedBy { it.fireAtMillis }
    }

    @Synchronized
    fun remove(id: String) = replaceAll(_reminders.value.filterNot { it.id == id })

    @Synchronized
    fun pruneExpired(nowMillis: Long) =
        replaceAll(_reminders.value.filter { it.fireAtMillis > nowMillis })

    @Synchronized
    fun clear() = replaceAll(emptyList())

    companion object {
        private const val KEY = "items"

        @Volatile
        private var instance: ReminderStore? = null

        fun get(context: Context): ReminderStore =
            instance ?: synchronized(this) {
                instance ?: ReminderStore(context).also { instance = it }
            }
    }
}
