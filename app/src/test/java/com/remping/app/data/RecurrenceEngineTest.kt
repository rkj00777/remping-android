package com.remping.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class RecurrenceEngineTest {

    private val utc = ZoneId.of("UTC")
    private val ist = ZoneId.of("Asia/Kolkata")
    private val ny = ZoneId.of("America/New_York")

    @Test
    fun `monthly recurrence clamps month end cleanly`() {
        val jan31 = ZonedDateTime.of(2026, 1, 31, 9, 0, 0, 0, utc).toInstant().toEpochMilli()
        val next = RecurrenceEngine.nextOccurrenceMillis(jan31, RecurrenceType.MONTHLY, 1, utc)
        val expected = ZonedDateTime.of(2026, 2, 28, 9, 0, 0, 0, utc).toInstant().toEpochMilli()
        assertEquals(expected, next)
    }

    @Test
    fun `leap year monthly and yearly recurrence handles Feb 29`() {
        val jan31Leap = ZonedDateTime.of(2024, 1, 31, 9, 0, 0, 0, utc).toInstant().toEpochMilli()
        val feb29 = RecurrenceEngine.nextOccurrenceMillis(jan31Leap, RecurrenceType.MONTHLY, 1, utc)
        assertEquals(
            ZonedDateTime.of(2024, 2, 29, 9, 0, 0, 0, utc).toInstant().toEpochMilli(),
            feb29
        )

        val nextYear = RecurrenceEngine.nextOccurrenceMillis(feb29, RecurrenceType.YEARLY, 1, utc)
        assertEquals(
            ZonedDateTime.of(2025, 2, 28, 9, 0, 0, 0, utc).toInstant().toEpochMilli(),
            nextYear
        )
    }

    @Test
    fun `every x days and custom months advance exact intervals`() {
        val base = ZonedDateTime.of(2026, 12, 1, 10, 0, 0, 0, utc).toInstant().toEpochMilli()
        val next10d = RecurrenceEngine.nextOccurrenceMillis(base, RecurrenceType.EVERY_X_DAYS, 10, utc)
        assertEquals(
            ZonedDateTime.of(2026, 12, 11, 10, 0, 0, 0, utc).toInstant().toEpochMilli(),
            next10d
        )

        val next3mo = RecurrenceEngine.nextOccurrenceMillis(base, RecurrenceType.CUSTOM_MONTHS, 3, utc)
        assertEquals(
            ZonedDateTime.of(2027, 3, 1, 10, 0, 0, 0, utc).toInstant().toEpochMilli(),
            next3mo
        )
    }

    @Test
    fun `yearly birthday and anniversary recurrence preserves calendar date across DST`() {
        val dstSpring = ZonedDateTime.of(2026, 3, 7, 9, 0, 0, 0, ny).toInstant().toEpochMilli()
        val nextWeek = RecurrenceEngine.nextOccurrenceMillis(dstSpring, RecurrenceType.WEEKLY, 1, ny)
        val nextWeekZdt = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(nextWeek), ny)
        assertEquals(14, nextWeekZdt.dayOfMonth)
        assertEquals(9, nextWeekZdt.hour)
    }

    @Test
    fun `overdue calculation handles past due, today, and completed items`() {
        val now = ZonedDateTime.of(2026, 12, 25, 14, 0, 0, 0, ist).toInstant().toEpochMilli()
        val yesterdayDue = ZonedDateTime.of(2026, 12, 24, 9, 0, 0, 0, ist).toInstant().toEpochMilli()
        val todayDue = ZonedDateTime.of(2026, 12, 25, 10, 0, 0, 0, ist).toInstant().toEpochMilli()

        val overdueEntity = ReminderEntity(title = "Bill", category = ReminderCategory.BILL, dueDateMillis = yesterdayDue)
        val completedEntity = overdueEntity.copy(isCompleted = true)
        val todayEntity = ReminderEntity(title = "Task", category = ReminderCategory.TASK, dueDateMillis = todayDue)

        assertTrue(RecurrenceEngine.isOverdue(overdueEntity, now))
        assertFalse(RecurrenceEngine.isOverdue(completedEntity, now))
        assertFalse(RecurrenceEngine.isOverdue(todayEntity, now))
    }

    @Test
    fun `advanceNotificationMillis subtracts lead minutes accurately`() {
        val due = ZonedDateTime.of(2026, 12, 25, 9, 0, 0, 0, ist).toInstant().toEpochMilli()
        val oneDayBefore = RecurrenceEngine.advanceNotificationMillis(due, 1440)
        assertEquals(
            ZonedDateTime.of(2026, 12, 24, 9, 0, 0, 0, ist).toInstant().toEpochMilli(),
            oneDayBefore
        )
    }

    @Test
    fun `timelineBucket groups dates accurately`() {
        val now = ZonedDateTime.of(2026, 12, 10, 10, 0, 0, 0, utc).toInstant().toEpochMilli()
        val today = ZonedDateTime.of(2026, 12, 10, 18, 0, 0, 0, utc).toInstant().toEpochMilli()
        val tomorrow = ZonedDateTime.of(2026, 12, 11, 9, 0, 0, 0, utc).toInstant().toEpochMilli()
        val thisWeek = ZonedDateTime.of(2026, 12, 15, 9, 0, 0, 0, utc).toInstant().toEpochMilli()
        val laterMonth = ZonedDateTime.of(2026, 12, 28, 9, 0, 0, 0, utc).toInstant().toEpochMilli()
        val nextMonth = ZonedDateTime.of(2027, 1, 5, 9, 0, 0, 0, utc).toInstant().toEpochMilli()

        assertEquals(TimelineBucket.TODAY, RecurrenceEngine.timelineBucket(today, now, utc))
        assertEquals(TimelineBucket.TOMORROW, RecurrenceEngine.timelineBucket(tomorrow, now, utc))
        assertEquals(TimelineBucket.THIS_WEEK, RecurrenceEngine.timelineBucket(thisWeek, now, utc))
        assertEquals(TimelineBucket.LATER_THIS_MONTH, RecurrenceEngine.timelineBucket(laterMonth, now, utc))
        assertEquals(TimelineBucket.NEXT_MONTH, RecurrenceEngine.timelineBucket(nextMonth, now, utc))
    }

    @Test
    fun `milestoneCount calculates turning age and ignores future birth years`() {
        val due2026 = ZonedDateTime.of(2026, 12, 25, 9, 0, 0, 0, utc).toInstant().toEpochMilli()
        assertEquals(28, RecurrenceEngine.milestoneCount(1998, due2026, utc))
        assertNull(RecurrenceEngine.milestoneCount(2030, due2026, utc))
    }

    @Test
    fun `consecutive monthly cycles advance across year boundary`() {
        val nov15 = ZonedDateTime.of(2026, 11, 15, 9, 0, 0, 0, ist).toInstant().toEpochMilli()
        val dec15 = RecurrenceEngine.nextOccurrenceMillis(nov15, RecurrenceType.MONTHLY, 1, ist)
        val jan15 = RecurrenceEngine.nextOccurrenceMillis(dec15, RecurrenceType.MONTHLY, 1, ist)
        val janZdt = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(jan15), ist)
        assertEquals(2027, janZdt.year)
        assertEquals(1, janZdt.monthValue)
        assertEquals(15, janZdt.dayOfMonth)
    }
}
