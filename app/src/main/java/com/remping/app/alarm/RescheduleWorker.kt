package com.remping.app.alarm

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.remping.app.RemPingApplication

class RescheduleWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as RemPingApplication
        val active = app.repository.getActiveReminders()
        active.forEach { app.scheduler.schedule(it) }
        return Result.success()
    }
}
