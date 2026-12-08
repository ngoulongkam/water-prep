package com.example.water_prep.data.local

import android.content.SharedPreferences
import com.example.water_prep.domain.model.Reminder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/** Text format of a saved reminder (unchanged from earlier versions). */
object ReminderCodec {
    fun encode(r: Reminder) = "${r.id}|${r.label}|${r.fireAtMillis}|${r.doseMl}"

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

/** Persists scheduled reminders and exposes them as a flow. */
@Singleton
class ReminderStorage @Inject constructor(
    @Named(PREFS_REMINDERS) private val prefs: SharedPreferences,
) {
    private val _reminders = MutableStateFlow(read())
    val reminders: StateFlow<List<Reminder>> = _reminders

    private fun read(): List<Reminder> =
        (prefs.getStringSet(KEY, emptySet()) ?: emptySet())
            .mapNotNull { ReminderCodec.decode(it) }
            .sortedBy { it.fireAtMillis }

    @Synchronized
    fun replaceAll(list: List<Reminder>) {
        prefs.edit().putStringSet(KEY, list.map(ReminderCodec::encode).toSet()).apply()
        _reminders.value = list.sortedBy { it.fireAtMillis }
    }

    @Synchronized
    fun remove(id: String) = replaceAll(_reminders.value.filterNot { it.id == id })

    @Synchronized
    fun pruneExpired(nowMillis: Long) =
        replaceAll(_reminders.value.filter { it.fireAtMillis > nowMillis })

    @Synchronized
    fun clear() = replaceAll(emptyList())

    private companion object {
        const val KEY = "items"
    }
}

const val PREFS_REMINDERS = "reminders"
