package community.flock.eco.workday.application.email.domain.model

/** Who a reminder goes to: whether they want reminders and mail at all, and where to send them. */
data class ReminderRecipient(
    val firstname: String,
    val email: String,
    val reminders: Boolean,
    val receiveEmail: Boolean,
)
