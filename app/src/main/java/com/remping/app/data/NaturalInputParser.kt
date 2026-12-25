package com.remping.app.data

import java.time.ZoneId
import java.time.ZonedDateTime

data class ParsedQuickInput(
    val suggestedCategory: ReminderCategory?,
    val suggestedAmount: Double?,
    val suggestedCurrency: String?,
    val suggestedRecurrence: RecurrenceType?,
    val suggestedDueMillis: Long?
)

object NaturalInputParser {

    fun parse(text: String, now: ZonedDateTime = ZonedDateTime.now()): ParsedQuickInput {
        val lower = text.lowercase()

        val category = when {
            listOf("bill", "electricity", "water", "rent", "insurance", "credit card", "emi", "recharge", "subscription", "wifi", "internet", "pay")
                .any { lower.contains(it) } -> ReminderCategory.BILL
            lower.contains("birthday") || lower.contains("bday") -> ReminderCategory.BIRTHDAY
            lower.contains("anniversary") -> ReminderCategory.ANNIVERSARY
            listOf("trip", "flight", "appointment", "passport", "concert", "wedding", "exam")
                .any { lower.contains(it) } -> ReminderCategory.FUTURE_ACTIVITY
            else -> null
        }

        val amountRegex = Regex("(₹|\\$|€|£|rs\\.?\\s?)(\\d+(?:\\.\\d{1,2})?)", RegexOption.IGNORE_CASE)
        val match = amountRegex.find(text)
        val currency = match?.groupValues?.get(1)?.let { raw ->
            when {
                raw.contains("rs", ignoreCase = true) || raw.contains("₹") -> "₹"
                raw.contains("$") -> "$"
                raw.contains("€") -> "€"
                raw.contains("£") -> "£"
                else -> null
            }
        }
        val amount = match?.groupValues?.get(2)?.toDoubleOrNull()

        val recurrence = when {
            lower.contains("monthly") || lower.contains("every month") -> RecurrenceType.MONTHLY
            lower.contains("weekly") || lower.contains("every week") -> RecurrenceType.WEEKLY
            lower.contains("yearly") || lower.contains("every year") || category == ReminderCategory.BIRTHDAY || category == ReminderCategory.ANNIVERSARY -> RecurrenceType.YEARLY
            else -> null
        }

        val baseTime = now.withHour(9).withMinute(0).withSecond(0).withNano(0)
        val dueZdt = when {
            lower.contains("today") -> baseTime.plusHours(3).coerceAtLeast(now.plusMinutes(30))
            lower.contains("tomorrow") -> baseTime.plusDays(1)
            lower.contains("next week") -> baseTime.plusWeeks(1)
            lower.contains("next month") -> baseTime.plusMonths(1)
            else -> null
        }

        return ParsedQuickInput(
            suggestedCategory = category,
            suggestedAmount = amount,
            suggestedCurrency = currency,
            suggestedRecurrence = recurrence,
            suggestedDueMillis = dueZdt?.withZoneSameInstant(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
        )
    }

    private fun ZonedDateTime.coerceAtLeast(min: ZonedDateTime): ZonedDateTime =
        if (this.isBefore(min)) min else this
}
