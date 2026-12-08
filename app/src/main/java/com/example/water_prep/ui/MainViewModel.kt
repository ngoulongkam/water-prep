package com.example.water_prep.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.water_prep.logic.WaterPrepCalculator
import com.example.water_prep.logic.WaterPrepResult
import com.example.water_prep.reminder.Reminder
import com.example.water_prep.reminder.ReminderScheduler
import com.example.water_prep.reminder.ReminderStore
import com.example.water_prep.storage.LastSubmission
import com.example.water_prep.storage.LastSubmissionStore
import kotlinx.coroutines.flow.StateFlow

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val submissionStore = LastSubmissionStore(app)
    private val reminderStore = ReminderStore.get(app)

    var width by mutableStateOf("")
        private set
    var length by mutableStateOf("")
        private set
    var height by mutableStateOf("")
        private set
    var result by mutableStateOf<WaterPrepResult?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var reminderMessage by mutableStateOf<String?>(null)
        private set

    /** The inputs the current [result] was calculated from. */
    private var calculatedFor by mutableStateOf<Triple<Int, Int, Int>?>(null)

    /** True only while the fields still match the displayed result. */
    val resultIsCurrent: Boolean
        get() = result != null && calculatedFor ==
            Triple(width.toIntOrNull(), length.toIntOrNull(), height.toIntOrNull())

    val reminders: StateFlow<List<Reminder>> = reminderStore.reminders

    init {
        submissionStore.load()?.let {
            width = it.widthCm.toString()
            length = it.lengthCm.toString()
            height = it.heightCm.toString()
            result = it.result
            calculatedFor = Triple(it.widthCm, it.lengthCm, it.heightCm)
        }
        reminderStore.pruneExpired(System.currentTimeMillis())
    }

    fun onWidthChange(v: String) { width = v.filter(Char::isDigit) }
    fun onLengthChange(v: String) { length = v.filter(Char::isDigit) }
    fun onHeightChange(v: String) { height = v.filter(Char::isDigit) }

    fun calculate() {
        val w = width.toIntOrNull()
        val l = length.toIntOrNull()
        val h = height.toIntOrNull()
        if (w == null || l == null || h == null || w <= 0 || l <= 0 || h <= 0) {
            error = "Enter width, length and height as whole numbers above 0."
            return
        }
        error = null
        val r = WaterPrepCalculator.calculate(w, l, h)
        result = r
        calculatedFor = Triple(w, l, h)
        submissionStore.save(LastSubmission(w, l, h, r))
    }

    fun scheduleReminders() {
        if (!resultIsCurrent) return
        result?.let {
            ReminderScheduler.schedule(getApplication(), it)
            reminderMessage = null
        }
    }

    fun onNotificationPermissionDenied() {
        reminderMessage = "Notifications are blocked, so no reminders were set. " +
            "Allow notifications for Water Prep in Android settings, then try again."
    }

    fun clearReminders() = ReminderScheduler.clearAll(getApplication())
}
