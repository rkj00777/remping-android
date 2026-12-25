package com.remping.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class RecurrenceEngineTest {

    private val zone = ZoneId.of("UTC")

    @Test
    fun `monthly recurrence clamps month end cleanly`() {
        val jan31 = ZonedDateTime.of(2026, 1, 31, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        val next = RecurrenceEngine.nextOccurrenceMillis(jan31, RecurrenceType.MONTHLY, 1, zone)
        val expected = ZonedDateTime.of(2026, 2, 28, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expected, next)
    }

    @Test
    fun `every x days advances exact interval`() {
        val base = ZonedDateTime.of(2026, 12, 1, 10, 0, 0, 0, zone).toInstant().toEpochMilli()
        val next = RecurrenceEngine.nextOccurrenceMillis(base, RecurrenceType.EVERY_X_DAYS, 10, zone)
        val expected = ZonedDateTime.of(2026, 12, 11, 10, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expected, next)
    }

    @Test
    fun `custom months advances by interval months`() {
        val base = ZonedDateTime.of(2026, 1, 15, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        val next = RecurrenceEngine.nextOccurrenceMillis(base, RecurrenceType.CUSTOM_MONTHS, 3, zone)
        val expected = ZonedDateTime.of(2026, 4, 15, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expected, next)
    }

    @Test
    fun `timelineBucket groups dates accurately`() {
        val now = ZonedDateTime.of(2026, 12, 10, 10, 0, 0, 0, zone).toInstant().toEpochMilli()
        val today = ZonedDateTime.of(2026, 12, 10, 18, 0, 0, 0, zone).toInstant().toEpochMilli()
        val tomorrow = ZonedDateTime.of(2026, 12, 11, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        val thisWeek = ZonedDateTime.of(2026, 12, 15, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        val laterMonth = ZonedDateTime.of(2026, 12, 28, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        val nextMonth = ZonedDateTime.of(2027, 1, 5, 9, 0, 0, 0, zone).toInstant().toEpochMilli()

        assertEquals(TimelineBucket.TODAY, RecurrenceEngine.timelineBucket(today, now, zone))
        assertEquals(TimelineBucket.TOMORROW, RecurrenceEngine.timelineBucket(tomorrow, now, zone))
        assertEquals(TimelineBucket.THIS_WEEK, RecurrenceEngine.timelineBucket(thisWeek, now, zone))
        assertEquals(TimelineBucket.LATER_THIS_MONTH, RecurrenceEngine.timelineBucket(laterMonth, now, zone))
        assertEquals(TimelineBucket.NEXT_MONTH, RecurrenceEngine.timelineBucket(nextMonth, now, zone))
    }

    @Test
    fun `milestoneCount calculates turning age and ignores future birth years`() {
        val due2026 = ZonedDateTime.of(2026, 12, 25, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(28, RecurrenceEngine.milestoneCount(1998, due2026, zone))
        assertNull(RecurrenceEngine.milestoneCount(2030, due2026, zone))
    }
}
