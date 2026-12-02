package community.flock.eco.workday.application.email.domain.model

/** A mail that fills the template [templateId] of the mail provider with [templateVariables]. */
data class EmailMessage(
    val recipientEmail: String,
    val recipientName: String?,
    val subject: String,
    val templateVariables: Map<String, String>,
    val templateId: Int,
)
