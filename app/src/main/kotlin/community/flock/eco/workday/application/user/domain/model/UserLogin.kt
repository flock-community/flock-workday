package community.flock.eco.workday.application.user.domain.model

/** A user who logged in, as the audit trail keeps it: who it was, without the accounts and authorities. */
data class UserLogin(
    val internalId: Long,
    val code: String,
    val name: String?,
    val email: String?,
)
