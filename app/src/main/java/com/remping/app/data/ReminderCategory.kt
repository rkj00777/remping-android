package com.remping.app.data

enum class ReminderCategory(
    val displayName: String,
    val shortLabel: String,
    val actionVerb: String,
    val helperHint: String
) {
    BILL(
        displayName = "Bill / Payment",
        shortLabel = "Bill",
        actionVerb = "Mark Paid",
        helperHint = "Preserves next billing cycle when marked paid"
    ),
    BIRTHDAY(
        displayName = "Birthday",
        shortLabel = "Birthday",
        actionVerb = "Wished",
        helperHint = "Yearly celebration with age & advance alerts"
    ),
    ANNIVERSARY(
        displayName = "Anniversary",
        shortLabel = "Anniversary",
        actionVerb = "Celebrated",
        helperHint = "Yearly milestone with anniversary year count"
    ),
    TASK(
        displayName = "Task",
        shortLabel = "Task",
        actionVerb = "Done",
        helperHint = "Personal task or to-do item"
    ),
    ONE_TIME(
        displayName = "One-Time Reminder",
        shortLabel = "One-Time",
        actionVerb = "Done",
        helperHint = "Quick one-off alert that clears when completed"
    ),
    FUTURE_ACTIVITY(
        displayName = "Future Activity",
        shortLabel = "Future",
        actionVerb = "Complete",
        helperHint = "Future-dated plan with early advance reminders"
    )
}
