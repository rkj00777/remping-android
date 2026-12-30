package com.remping.app.data

enum class ReminderCategory(
    val displayName: String,
    val shortLabel: String,
    val subtitle: String,
    val actionVerb: String,
    val helperHint: String
) {
    BILL(
        displayName = "Bills & Payments",
        shortLabel = "Bills",
        subtitle = "Recurring bills & EMIs",
        actionVerb = "Mark Paid",
        helperHint = "Preserves next billing cycle when marked paid"
    ),
    BIRTHDAY(
        displayName = "Birthday",
        shortLabel = "Birthday",
        subtitle = "Yearly age milestones",
        actionVerb = "Wished",
        helperHint = "Yearly celebration with age & advance alerts"
    ),
    ANNIVERSARY(
        displayName = "Anniversary",
        shortLabel = "Anniversary",
        subtitle = "Special yearly dates",
        actionVerb = "Celebrated",
        helperHint = "Yearly milestone with anniversary year count"
    ),
    TASK(
        displayName = "Tasks",
        shortLabel = "Tasks",
        subtitle = "To-dos & follow-ups",
        actionVerb = "Done",
        helperHint = "Personal task or to-do item"
    ),
    ONE_TIME(
        displayName = "One-time",
        shortLabel = "One-time",
        subtitle = "Single quick alert",
        actionVerb = "Done",
        helperHint = "Quick one-off alert that clears when completed"
    ),
    // Enum name preserved as FUTURE_ACTIVITY for Room DB backward compatibility
    FUTURE_ACTIVITY(
        displayName = "Others",
        shortLabel = "Others",
        subtitle = "Trips, appointments & more",
        actionVerb = "Complete",
        helperHint = "Any custom event, trip, appointment, or milestone"
    )
}
