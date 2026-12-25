package com.remping.app.data

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

enum class TimelineBucket(val label: String) {
    TODAY("Today"),
    TOMORROW("Tomorrow"),
    THIS_WEEK("This Week"),
    LATER_THIS_MONTH("Later This Month"),
    NEXT_MONTH("Next Month"),
    LATER("Future")
}

object RecurrenceEngine {

    fun nextOccurrenceMillis(
        currentDueMillis: Long,
        recurrence: RecurrenceType,
        customInterval: Int = 1,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        if (recurrence == RecurrenceType.NONE) return currentDueMillis
        val interval = customInterval.coerceAtLeast(1).toLong()
        val currentZdt = Instant.ofEpochMilli(currentDueMillis).atZone(zoneId)
        val nextZdt: ZonedDateTime = when (recurrence) {
            RecurrenceType.NONE -> currentZdt
            RecurrenceType.WEEKLY -> currentZdt.plusWeeks(1)
            RecurrenceType.MONTHLY -> currentZdt.plusMonths(1)
            RecurrenceType.YEARLY -> currentZdt.plusYears(1)
            RecurrenceType.EVERY_X_DAYS -> currentZdt.plusDays(interval)
            RecurrenceType.CUSTOM_MONTHS -> currentZdt.plusMonths(interval)
        }
        return nextZdt.toInstant().toEpochMilli()
    }

    fun advanceNotificationMillis(dueDateMillis: Long, leadMinutes: Int): Long {
        return dueDateMillis - leadMinutes.coerceAtLeast(0).toLong() * 60_000L
    }

    fun daysUntil(
        dueDateMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val dueDate: LocalDate = Instant.ofEpochMilli(dueDateMillis).atZone(zoneId).toLocalDate()
        val today: LocalDate = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        return ChronoUnit.DAYS.between(today, dueDate)
    }

    fun isOverdue(reminder: ReminderEntity, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (reminder.isCompleted) return false
        return reminder.dueDateMillis < nowMillis && daysUntil(reminder.dueDateMillis, nowMillis) < 0
    }

    fun timelineBucket(
        dueDateMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): TimelineBucket {
        val dueDate = Instant.ofEpochMilli(dueDateMillis).atZone(zoneId).toLocalDate()
        val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        val days = ChronoUnit.DAYS.between(today, dueDate)

        val currentYm = YearMonth.from(today)
        val dueYm = YearMonth.from(dueDate)

        return when {
            days <= 0 -> TimelineBucket.TODAY
            days == 1L -> TimelineBucket.TOMORROW
            days <= 7 -> TimelineBucket.THIS_WEEK
            dueYm == currentYm -> TimelineBucket.LATER_THIS_MONTH
            dueYm == currentYm.plusMonths(1) -> TimelineBucket.NEXT_MONTH
            else -> TimelineBucket.LATER
        }
    }

    fun formatCountdown(
        dueDateMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val days = daysUntil(dueDateMillis, nowMillis, zoneId)
        return when {
            days < -1 -> "Overdue ${-days}d"
            days == -1L -> "Yesterday"
            days == 0L -> "Today"
            days == 1L -> "Tomorrow"
            days < 7 -> "In ${days}d"
            days < 30 -> {
                val w = days / 7
                val d = days % 7
                if (d == 0L) "In ${w}w" else "In ${w}w ${d}d"
            }
            days < 365 -> "In ${days / 30}mo"
            else -> "In ${days / 365}y"
        }
    }

    fun milestoneCount(
        milestoneYear: Int?,
        dueDateMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Int? {
        if (milestoneYear == null || milestoneYear <= 1900) return null
        val dueYear = Instant.ofEpochMilli(dueDateMillis).atZone(zoneId).year
        val diff = dueYear - milestoneYear
        return if (diff > 0) diff else null
    }

    fun formatLeadTime(leadMinutes: Int): String = when {
        leadMinutes <= 0 -> "On due date"
        leadMinutes == 60 -> "1 hour before"
        leadMinutes == 1440 -> "1 day before"
        leadMinutes == 4320 -> "3 days before"
        leadMinutes == 10080 -> "7 days before"
        leadMinutes % 1440 == 0 -> "${leadMinutes / 1440} days before"
        leadMinutes % 60 == 0 -> "${leadMinutes / 60} hours before"
        else -> "$leadMinutes min before"
    }
}
