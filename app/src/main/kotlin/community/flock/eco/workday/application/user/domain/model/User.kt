package community.flock.eco.workday.application.user.domain.model

import java.io.Serializable
import java.time.LocalDateTime

// Serializable: the principal of a logged-in user holds its user, and Spring Session stores the
// security context, principal included, in the database.
data class User(
    val internalId: Long,
    val code: String,
    val name: String?,
    val email: String,
    val enabled: Boolean,
    val authorities: Set<String>,
    val accounts: Set<UserAccount>,
    // The column lacks NOT NULL, so rows from before it was filled can have none.
    val created: LocalDateTime?,
) : Serializable
