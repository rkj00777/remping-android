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
            amount = if (reminder.category == ReminderCategory.BILL || reminder.category == ReminderCategory.FUTURE_ACTIVITY) reminder.amount else null,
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
}
