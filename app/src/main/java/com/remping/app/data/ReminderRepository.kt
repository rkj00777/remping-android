package com.remping.app.data

import com.remping.app.alarm.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import java.time.ZonedDateTime

sealed class CompletionOutcome {
    data class CompletedOneTime(val previous: ReminderEntity) : CompletionOutcome()
    data class AdvancedRecurring(val previous: ReminderEntity, val updated: ReminderEntity) : CompletionOutcome()
}

class ReminderRepository(
    private val dao: ReminderDao,
    private val scheduler: ReminderScheduler
) {
    fun observeAll(): Flow<List<ReminderEntity>> = dao.observeAll()

    fun observeById(id: Long): Flow<ReminderEntity?> = dao.observeById(id)

    fun observeHistoryForReminder(id: Long): Flow<List<CompletionHistoryEntity>> =
        dao.observeHistoryForReminder(id)

    fun observeRecentHistory(): Flow<List<CompletionHistoryEntity>> =
        dao.observeRecentHistory()

    suspend fun getById(id: Long): ReminderEntity? = dao.getById(id)

    suspend fun getActiveReminders(): List<ReminderEntity> = dao.getActiveReminders()

    suspend fun upsert(reminder: ReminderEntity): Long {
        val cleanTitle = reminder.title.trim().ifEmpty { "Untitled Reminder" }
        val sanitized = reminder.copy(
            title = cleanTitle,
            customInterval = reminder.customInterval.coerceAtLeast(1),
            amount = if (reminder.category == ReminderCategory.BILL) reminder.amount else null,
            isAutoPay = if (reminder.category == ReminderCategory.BILL) reminder.isAutoPay else false
        )
        val id = if (sanitized.id == 0L) {
            dao.insert(sanitized)
        } else {
            dao.update(sanitized)
            sanitized.id
        }
        val saved = sanitized.copy(id = id)
        if (saved.isCompleted) {
            scheduler.cancel(saved.id)
        } else {
            scheduler.schedule(saved)
        }
        return id
    }

    suspend fun completeOrAdvance(reminder: ReminderEntity): CompletionOutcome {
        val now = System.currentTimeMillis()
        dao.insertHistory(
            CompletionHistoryEntity(
                reminderId = reminder.id,
                reminderTitle = reminder.title,
                category = reminder.category,
                completedAtMillis = now,
                amountPaid = reminder.amount,
                currencySymbol = reminder.currencySymbol
            )
        )

        return if (reminder.recurrence == RecurrenceType.NONE) {
            val completed = reminder.copy(
                isCompleted = true,
                completedAtMillis = now
            )
            dao.update(completed)
            scheduler.cancel(completed.id)
            CompletionOutcome.CompletedOneTime(reminder)
        } else {
            val nextDue = RecurrenceEngine.nextOccurrenceMillis(
                currentDueMillis = reminder.dueDateMillis,
                recurrence = reminder.recurrence,
                customInterval = reminder.customInterval
            )
            val advanced = reminder.copy(
                dueDateMillis = nextDue,
                isCompleted = false,
                completedAtMillis = now
            )
            dao.update(advanced)
            scheduler.schedule(advanced)
            CompletionOutcome.AdvancedRecurring(previous = reminder, updated = advanced)
        }
    }

    /**
     * For recurring items: detaches this single occurrence as an edited one-time item
     * and advances the recurring series to the following cycle.
     */
    suspend fun editSingleOccurrence(original: ReminderEntity, editedOccurrence: ReminderEntity) {
        if (original.recurrence == RecurrenceType.NONE) {
            upsert(editedOccurrence)
            return
        }
        val oneTime = editedOccurrence.copy(
            id = 0L,
            recurrence = RecurrenceType.NONE,
            isCompleted = false
        )
        upsert(oneTime)

        val nextDue = RecurrenceEngine.nextOccurrenceMillis(
            currentDueMillis = original.dueDateMillis,
            recurrence = original.recurrence,
            customInterval = original.customInterval
        )
        upsert(original.copy(dueDateMillis = nextDue))
    }

    suspend fun restore(previous: ReminderEntity) {
        dao.update(previous)
        if (previous.isCompleted) {
            scheduler.cancel(previous.id)
        } else {
            scheduler.schedule(previous)
        }
    }

    suspend fun delete(reminder: ReminderEntity) {
        scheduler.cancel(reminder.id)
        dao.delete(reminder)
    }

    suspend fun snooze(id: Long, snoozeMinutes: Int = 60) {
        val existing = dao.getById(id) ?: return
        val newTrigger = System.currentTimeMillis() + snoozeMinutes * 60_000L
        if (existing.recurrence == RecurrenceType.NONE) {
            val updated = existing.copy(dueDateMillis = newTrigger)
            dao.update(updated)
        }
        scheduler.scheduleSnooze(existing.id, newTrigger)
    }

    suspend fun seedSampleDataIfEmpty() {
        if (dao.countAll() > 0) return
        val now = ZonedDateTime.now().withSecond(0).withNano(0)
        val samples = listOf(
            ReminderEntity(
                title = "Electricity Bill (BESCOM)",
                category = ReminderCategory.BILL,
                dueDateMillis = now.plusHours(4).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.MONTHLY,
                amount = 1850.0,
                currencySymbol = "₹",
                isImportant = true,
                leadMinutes = 1440,
                notes = "Consumer ID: 4029-8812 • Pay via UPI before 8 PM"
            ),
            ReminderEntity(
                title = "Health Insurance Renewal",
                category = ReminderCategory.BILL,
                dueDateMillis = now.plusDays(5).withHour(10).withMinute(0).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.YEARLY,
                amount = 14500.0,
                currencySymbol = "₹",
                isImportant = true,
                leadMinutes = 10080,
                notes = "Family floater policy • Download 80D receipt"
            ),
            ReminderEntity(
                title = "HDFC Credit Card Bill",
                category = ReminderCategory.BILL,
                dueDateMillis = now.plusDays(11).withHour(11).withMinute(0).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.MONTHLY,
                amount = 8420.0,
                currencySymbol = "₹",
                isAutoPay = false,
                leadMinutes = 4320,
                notes = "Check statement before paying full amount"
            ),
            ReminderEntity(
                title = "Ananya's Birthday",
                category = ReminderCategory.BIRTHDAY,
                dueDateMillis = now.plusDays(3).withHour(9).withMinute(0).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.YEARLY,
                personName = "Ananya Sharma",
                relationship = "Sister",
                milestoneYear = 1998,
                isImportant = true,
                leadMinutes = 1440,
                notes = "Order truffle cake & wireless earbuds"
            ),
            ReminderEntity(
                title = "Wedding Anniversary",
                category = ReminderCategory.ANNIVERSARY,
                dueDateMillis = now.plusDays(16).withHour(18).withMinute(30).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.YEARLY,
                personName = "Riya & Arjun",
                relationship = "Spouse",
                milestoneYear = 2021,
                isImportant = true,
                leadMinutes = 4320,
                notes = "Book rooftop table for 8 PM"
            ),
            ReminderEntity(
                title = "Pick up dry cleaning",
                category = ReminderCategory.TASK,
                dueDateMillis = now.plusHours(2).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.NONE,
                leadMinutes = 60,
                notes = "Receipt #214 at corner laundry"
            ),
            ReminderEntity(
                title = "Call vehicle service center",
                category = ReminderCategory.ONE_TIME,
                dueDateMillis = now.plusDays(1).withHour(10).withMinute(30).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.NONE,
                leadMinutes = 60,
                notes = "Confirm 20,000 km inspection slot"
            ),
            ReminderEntity(
                title = "Passport Renewal Appointment",
                category = ReminderCategory.FUTURE_ACTIVITY,
                dueDateMillis = now.plusDays(34).withHour(9).withMinute(30).toInstant().toEpochMilli(),
                recurrence = RecurrenceType.NONE,
                isImportant = true,
                leadMinutes = 10080,
                notes = "Carry Aadhaar, PAN, and old passport to PSK"
            )
        )
        val ids = dao.insertAll(samples)
        samples.forEachIndexed { index, item ->
            val id = ids.getOrNull(index) ?: (index + 1).toLong()
            scheduler.schedule(item.copy(id = id))
        }
    }
}
