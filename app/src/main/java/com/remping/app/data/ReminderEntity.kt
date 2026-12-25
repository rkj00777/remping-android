package com.remping.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: ReminderCategory,
    val dueDateMillis: Long,
    val recurrence: RecurrenceType = RecurrenceType.NONE,
    val customInterval: Int = 1,
    val amount: Double? = null,
    val currencySymbol: String = "₹",
    val isAutoPay: Boolean = false,
    val isImportant: Boolean = false,
    val leadMinutes: Int = 1440,
    val personName: String = "",
    val relationship: String = "",
    val milestoneYear: Int? = null,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)
