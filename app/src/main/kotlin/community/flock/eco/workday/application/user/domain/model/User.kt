package community.flock.eco.workday.application.user.domain.model

import java.time.LocalDateTime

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
)
