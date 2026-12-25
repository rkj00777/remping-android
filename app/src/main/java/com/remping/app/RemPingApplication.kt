package com.remping.app

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.remping.app.alarm.ReminderAlarmReceiver
import com.remping.app.alarm.ReminderScheduler
import com.remping.app.alarm.RescheduleWorker
import com.remping.app.data.RemPingDatabase
import com.remping.app.data.ReminderRepository
import com.remping.app.data.UserPreferencesRepository
import java.util.concurrent.TimeUnit

class RemPingApplication : Application() {
    val database by lazy { RemPingDatabase.getInstance(this) }
    val scheduler by lazy { ReminderScheduler(this) }
    val repository by lazy { ReminderRepository(database.reminderDao(), scheduler) }
    val preferencesRepository by lazy { UserPreferencesRepository(this) }

    override fun onCreate() {
        super.onCreate()
        ReminderAlarmReceiver.ensureChannel(this)

        val workRequest = PeriodicWorkRequestBuilder<RescheduleWorker>(12, TimeUnit.HOURS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "remping_reschedule_guard",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
