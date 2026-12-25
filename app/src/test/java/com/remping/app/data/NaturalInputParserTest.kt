package com.remping.app.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class NaturalInputParserTest {

    @Test
    fun `parses bill amount currency and monthly recurrence`() {
        val now = ZonedDateTime.of(2026, 12, 25, 10, 0, 0, 0, ZoneId.of("UTC"))
        val parsed = NaturalInputParser.parse("Pay electricity bill ₹1850 tomorrow monthly", now)

        assertEquals(ReminderCategory.BILL, parsed.suggestedCategory)
        assertEquals(1850.0, parsed.suggestedAmount!!, 0.01)
        assertEquals("₹", parsed.suggestedCurrency)
        assertEquals(RecurrenceType.MONTHLY, parsed.suggestedRecurrence)
    }

    @Test
    fun `parses birthday and defaults to yearly`() {
        val parsed = NaturalInputParser.parse("Ananya birthday next week")
        assertEquals(ReminderCategory.BIRTHDAY, parsed.suggestedCategory)
        assertEquals(RecurrenceType.YEARLY, parsed.suggestedRecurrence)
    }
}
