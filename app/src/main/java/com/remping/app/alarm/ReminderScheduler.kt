package com.remping.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.ReminderEntity

class ReminderScheduler(private val context: Context) {

    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(reminder: ReminderEntity) {
        if (reminder.isCompleted || reminder.id <= 0L) return

        val now = System.currentTimeMillis()
        // Cancel any stale alarms for this ID before rescheduling
        cancel(reminder.id)

        // 1. Schedule advance alert if configured and in the future
        if (reminder.leadMinutes > 0) {
            val advanceAt = RecurrenceEngine.advanceNotificationMillis(
                dueDateMillis = reminder.dueDateMillis,
                leadMinutes = reminder.leadMinutes
            )
            if (advanceAt > now + 5_000L) {
                scheduleExactOrFallback(
                    triggerAtMillis = advanceAt,
                    pendingIntent = buildPendingIntent(
                        reminderId = reminder.id,
                        isAdvance = true,
                        requestCode = (reminder.id * 2).toInt()
                    )
                )
            }
        }

        // 2. Schedule due-date alert
        val dueAt = reminder.dueDateMillis.coerceAtLeast(now + 5_000L)
        scheduleExactOrFallback(
            triggerAtMillis = dueAt,
            pendingIntent = buildPendingIntent(
                reminderId = reminder.id,
                isAdvance = false,
                requestCode = (reminder.id * 2 + 1).toInt()
            )
        )
    }

    fun scheduleSnooze(reminderId: Long, triggerAtMillis: Long) {
        if (reminderId <= 0L) return
        val safeTrigger = triggerAtMillis.coerceAtLeast(System.currentTimeMillis() + 5_000L)
        scheduleExactOrFallback(
            triggerAtMillis = safeTrigger,
            pendingIntent = buildPendingIntent(
                reminderId = reminderId,
                isAdvance = false,
                requestCode = (reminderId * 2 + 1).toInt()
            )
        )
    }

    fun cancel(reminderId: Long) {
        if (reminderId <= 0L) return
        alarmManager.cancel(
            buildPendingIntent(reminderId, isAdvance = true, requestCode = (reminderId * 2).toInt())
        )
        alarmManager.cancel(
            buildPendingIntent(reminderId, isAdvance = false, requestCode = (reminderId * 2 + 1).toInt())
        )
        ReminderAlarmReceiver.cancelNotificationsFor(context, reminderId)
    }

    private fun scheduleExactOrFallback(triggerAtMillis: Long, pendingIntent: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun buildPendingIntent(
        reminderId: Long,
        isAdvance: Boolean,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ReminderAlarmReceiver.ACTION_FIRE_REMINDER
            putExtra(ReminderAlarmReceiver.EXTRA_REMINDER_ID, reminderId)
            putExtra(ReminderAlarmReceiver.EXTRA_IS_ADVANCE, isAdvance)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
