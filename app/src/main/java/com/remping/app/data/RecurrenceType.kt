package com.remping.app.data

enum class RecurrenceType(val label: String) {
    NONE("One-time"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly"),
    EVERY_X_DAYS("Every X days"),
    CUSTOM_MONTHS("Custom (months)");

    fun badgeLabel(customInterval: Int): String = when (this) {
        NONE -> "Once"
        WEEKLY -> "Weekly"
        MONTHLY -> "Monthly"
        YEARLY -> "Yearly"
        EVERY_X_DAYS -> "Every ${customInterval.coerceAtLeast(1)}d"
        CUSTOM_MONTHS -> "Every ${customInterval.coerceAtLeast(1)}mo"
    }
}
