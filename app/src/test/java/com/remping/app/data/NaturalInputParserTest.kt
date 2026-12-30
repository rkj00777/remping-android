package com.remping.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class NaturalInputParserTest {

    @Test
    fun `parses comma formatted bill amount and ordinal day of month`() {
        val now = ZonedDateTime.of(2026, 12, 10, 10, 0, 0, 0, ZoneId.systemDefault())
        val parsed = NaturalInputParser.parse("Electricity bill ₹4,320 on the 15th every month", now)

        assertEquals(ReminderCategory.BILL, parsed.suggestedCategory)
        assertEquals(4320.0, parsed.suggestedAmount!!, 0.01)
        assertEquals("₹", parsed.suggestedCurrency)
        assertEquals(RecurrenceType.MONTHLY, parsed.suggestedRecurrence)
        assertNotNull(parsed.suggestedDueMillis)

        val dueZdt = Instant.ofEpochMilli(parsed.suggestedDueMillis!!).atZone(ZoneId.systemDefault())
        assertEquals(15, dueZdt.dayOfMonth)
        assertEquals(12, dueZdt.monthValue)
    }

    @Test
    fun `ordinal day already passed this month rolls to next month`() {
        val now = ZonedDateTime.of(2026, 12, 20, 10, 0, 0, 0, ZoneId.systemDefault())
        val parsed = NaturalInputParser.parse("Rent ₹18,500 on the 5th every month", now)

        assertEquals(18500.0, parsed.suggestedAmount!!, 0.01)
        val dueZdt = Instant.ofEpochMilli(parsed.suggestedDueMillis!!).atZone(ZoneId.systemDefault())
        assertEquals(5, dueZdt.dayOfMonth)
        assertEquals(1, dueZdt.monthValue)
        assertEquals(2027, dueZdt.year)
    }

    @Test
    fun `parses birthday and defaults to yearly`() {
        val parsed = NaturalInputParser.parse("Ananya birthday next week")
        assertEquals(ReminderCategory.BIRTHDAY, parsed.suggestedCategory)
        assertEquals(RecurrenceType.YEARLY, parsed.suggestedRecurrence)
    }

    @Test
    fun `parses advance lead time and Others category keywords`() {
        val now = ZonedDateTime.of(2026, 12, 10, 10, 0, 0, 0, ZoneId.systemDefault())
        val bill = NaturalInputParser.parse("Electricity bill ₹4,320 on the 15th every month, remind me one day before.", now)
        assertEquals(1440, bill.suggestedLeadMinutes)

        val trip = NaturalInputParser.parse("Japan trip next month", now)
        assertEquals(ReminderCategory.FUTURE_ACTIVITY, trip.suggestedCategory)
        assertEquals("Others", trip.suggestedCategory?.displayName)
    }
}
