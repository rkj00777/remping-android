package com.remping.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completion_history")
data class CompletionHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val reminderId: Long,
    val reminderTitle: String,
    val category: ReminderCategory,
    val completedAtMillis: Long,
    val amountPaid: Double? = null,
    val currencySymbol: String = "₹"
)
