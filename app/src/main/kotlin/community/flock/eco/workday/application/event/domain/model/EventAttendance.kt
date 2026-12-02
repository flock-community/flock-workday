package community.flock.eco.workday.application.event.domain.model

/** An attendance together with the event it is of. */
data class EventAttendance(
    val event: Event,
    val eventDay: EventDay,
) {
    /** The budget the attendance counts against: its own, or else the one that follows from the type of the event. */
    val budgetCategory: BudgetCategory? get() = eventDay.budgetCategory ?: event.budgetCategory
}
