package com.example.water_prep.data.reminder

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.water_prep.domain.repository.ReminderRepository
import com.example.water_prep.util.format2
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val reminders: ReminderRepository,
    private val notifications: NotificationHelper,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val id = inputData.getString(KEY_ID) ?: return Result.failure()
        val label = inputData.getString(KEY_LABEL) ?: "Reminder"
        val ml = inputData.getDouble(KEY_ML, 0.0)
        notifications.show(
            id.hashCode(),
            "$label: Biological Enhancer",
            "Add ${ml.format2()} ml of Biological Enhancer today.",
        )
        reminders.markFired(id)
        return Result.success()
    }

    companion object {
        const val KEY_ID = "id"
        const val KEY_LABEL = "label"
        const val KEY_ML = "ml"
    }
}
