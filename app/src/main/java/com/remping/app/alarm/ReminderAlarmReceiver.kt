package com.remping.app.alarm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.remping.app.MainActivity
import com.remping.app.R
import com.remping.app.RemPingApplication
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return
        val isAdvance = intent.getBooleanExtra(EXTRA_IS_ADVANCE, false)

        val pendingResult = goAsync()
        val app = context.applicationContext as RemPingApplication

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_FIRE_REMINDER -> {
                        val reminder = app.repository.getById(reminderId)
                        if (reminder != null && !reminder.isCompleted) {
                            showNotification(context, reminder, isAdvance)
                        }
                    }
                    ACTION_COMPLETE_REMINDER -> {
                        val reminder = app.repository.getById(reminderId)
                        if (reminder != null) {
                            app.repository.completeOrAdvance(reminder)
                        }
                        cancelNotificationsFor(context, reminderId)
                    }
                    ACTION_SNOOZE_REMINDER -> {
                        app.repository.snooze(reminderId, snoozeMinutes = 60)
                        cancelNotificationsFor(context, reminderId)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(
        context: Context,
        reminder: ReminderEntity,
        isAdvance: Boolean
    ) {
        ensureChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_REMINDER_ID, reminder.id)
        }
        val openPending = PendingIntent.getActivity(
            context,
            reminder.id.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val completeIntent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_COMPLETE_REMINDER
            putExtra(EXTRA_REMINDER_ID, reminder.id)
        }
        val completePending = PendingIntent.getBroadcast(
            context,
            (reminder.id + 100_000).toInt(),
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ACTION_SNOOZE_REMINDER
            putExtra(EXTRA_REMINDER_ID, reminder.id)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context,
            (reminder.id + 200_000).toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val headerTitle = if (isAdvance) {
            "Upcoming: ${reminder.title}"
        } else {
            reminder.title
        }

        val subtitle = buildString {
            append(reminder.category.displayName)
            if (isAdvance) {
                append(" • ${RecurrenceEngine.formatCountdown(reminder.dueDateMillis)}")
            }
            if (reminder.category == ReminderCategory.BILL && reminder.amount != null) {
                append(" • ${reminder.currencySymbol}${String.format("%.2f", reminder.amount)}")
            }
            if (reminder.notes.isNotBlank()) {
                append(" — ${reminder.notes}")
            }
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_remping_launcher)
            .setContentTitle(headerTitle)
            .setContentText(subtitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(subtitle))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, reminder.category.actionVerb, completePending)
            .addAction(0, "Snooze 1h", snoozePending)

        val notificationId = if (isAdvance) (reminder.id + 50_000).toInt() else reminder.id.toInt()
        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }

    companion object {
        const val CHANNEL_ID = "remping_alerts_channel"
        const val ACTION_FIRE_REMINDER = "com.remping.app.ACTION_FIRE_REMINDER"
        const val ACTION_COMPLETE_REMINDER = "com.remping.app.ACTION_COMPLETE_REMINDER"
        const val ACTION_SNOOZE_REMINDER = "com.remping.app.ACTION_SNOOZE_REMINDER"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_IS_ADVANCE = "extra_is_advance"

        fun cancelNotificationsFor(context: Context, reminderId: Long) {
            val manager = NotificationManagerCompat.from(context)
            manager.cancel(reminderId.toInt())
            manager.cancel((reminderId + 50_000).toInt())
        }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "RemPing Alerts",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Due-date and advance reminders for bills, birthdays, anniversaries, and tasks"
                    }
                    manager.createNotificationChannel(channel)
                }
            }
        }
    }
}
