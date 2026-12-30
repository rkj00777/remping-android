package com.remping.app.data

import java.time.ZoneId
import java.time.ZonedDateTime

data class ParsedQuickInput(
    val suggestedCategory: ReminderCategory?,
    val suggestedAmount: Double?,
    val suggestedCurrency: String?,
    val suggestedRecurrence: RecurrenceType?,
    val suggestedDueMillis: Long?,
    val suggestedLeadMinutes: Int? = null
)

object NaturalInputParser {

    fun parse(text: String, now: ZonedDateTime = ZonedDateTime.now()): ParsedQuickInput {
        val lower = text.lowercase()

        val category = when {
            listOf("bill", "electricity", "water", "rent", "insurance", "credit card", "emi", "recharge", "subscription", "wifi", "internet", "pay")
                .any { lower.contains(it) } -> ReminderCategory.BILL
            lower.contains("birthday") || lower.contains("bday") -> ReminderCategory.BIRTHDAY
            lower.contains("anniversary") -> ReminderCategory.ANNIVERSARY
            listOf("trip", "flight", "appointment", "passport", "concert", "wedding", "exam", "service", "admission", "registration", "maturity")
                .any { lower.contains(it) } -> ReminderCategory.FUTURE_ACTIVITY
            else -> null
        }

        // Supports comma-separated numbers like ₹4,320 or $1,250.50 or Rs. 500
        val amountRegex = Regex("(₹|\\$|€|£|rs\\.?\\s?)(\\d{1,3}(?:,\\d{3})*(?:\\.\\d{1,2})?|\\d+(?:\\.\\d{1,2})?)", RegexOption.IGNORE_CASE)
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
        val amount = match?.groupValues?.get(2)?.replace(",", "")?.toDoubleOrNull()

        val recurrence = when {
            lower.contains("monthly") || lower.contains("every month") -> RecurrenceType.MONTHLY
            lower.contains("weekly") || lower.contains("every week") -> RecurrenceType.WEEKLY
            lower.contains("yearly") || lower.contains("every year") || category == ReminderCategory.BIRTHDAY || category == ReminderCategory.ANNIVERSARY -> RecurrenceType.YEARLY
            else -> null
        }

        val leadMinutes = when {
            lower.contains("one week before") || lower.contains("1 week before") || lower.contains("7 days before") -> 10080
            lower.contains("3 days before") || lower.contains("three days before") -> 4320
            lower.contains("one day before") || lower.contains("1 day before") || lower.contains("day before") -> 1440
            lower.contains("one hour before") || lower.contains("1 hour before") -> 60
            lower.contains("on due date") || lower.contains("at due time") -> 0
            else -> null
        }

        val baseTime = now.withHour(9).withMinute(0).withSecond(0).withNano(0)
        val dayOfMonthRegex = Regex("\\b(?:on\\s+(?:the\\s+)?)?(\\d{1,2})(?:st|nd|rd|th)\\b", RegexOption.IGNORE_CASE)
        val dayMatch = dayOfMonthRegex.find(lower)
        val parsedDay = dayMatch?.groupValues?.get(1)?.toIntOrNull()?.takeIf { it in 1..31 }

        val dueZdt = when {
            lower.contains("today") -> baseTime.plusHours(3).coerceAtLeast(now.plusMinutes(30))
            lower.contains("tomorrow") -> baseTime.plusDays(1)
            lower.contains("next week") -> baseTime.plusWeeks(1)
            lower.contains("next month") -> baseTime.plusMonths(1)
            parsedDay != null -> {
                val clampedCurrentMonth = baseTime.withDayOfMonth(parsedDay.coerceAtMost(baseTime.toLocalDate().lengthOfMonth()))
                if (clampedCurrentMonth.isAfter(now)) {
                    clampedCurrentMonth
                } else {
                    val nextMonthBase = baseTime.plusMonths(1)
                    nextMonthBase.withDayOfMonth(parsedDay.coerceAtMost(nextMonthBase.toLocalDate().lengthOfMonth()))
                }
            }
            else -> null
        }

        return ParsedQuickInput(
            suggestedCategory = category,
            suggestedAmount = amount,
            suggestedCurrency = currency,
            suggestedRecurrence = recurrence,
            suggestedDueMillis = dueZdt?.withZoneSameInstant(ZoneId.systemDefault())?.toInstant()?.toEpochMilli(),
            suggestedLeadMinutes = leadMinutes
        )
    }

    private fun ZonedDateTime.coerceAtLeast(min: ZonedDateTime): ZonedDateTime =
        if (this.isBefore(min)) min else this
}
