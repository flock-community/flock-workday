package community.flock.eco.workday.application.audit.domain.model

/** Who made a change: the code of the user, and the name the user had at that moment. */
data class AuditActor(
    val code: String,
    val name: String?,
)
