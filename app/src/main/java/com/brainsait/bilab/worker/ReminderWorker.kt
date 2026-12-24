package com.brainsait.bilab.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.brainsait.bilab.util.showReminderNotification

/** Fires once a day (WorkManager periodic) and shows the practice reminder. */
class ReminderWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result = runCatching {
        applicationContext.showReminderNotification()
    }.fold({ Result.success() }, { Result.retry() })
}
