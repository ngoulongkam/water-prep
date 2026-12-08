package com.example.water_prep.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.water_prep.logic.format2

class ReminderWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val id = inputData.getString(ReminderScheduler.KEY_ID) ?: return Result.failure()
        val label = inputData.getString(ReminderScheduler.KEY_LABEL) ?: "Reminder"
        val ml = inputData.getDouble(ReminderScheduler.KEY_ML, 0.0)
        NotificationHelper.show(
            applicationContext,
            id.hashCode(),
            "$label: Biological Enhancer",
            "Add ${ml.format2()} ml of Biological Enhancer today.",
        )
        ReminderStore.get(applicationContext).remove(id)
        return Result.success()
    }
}
