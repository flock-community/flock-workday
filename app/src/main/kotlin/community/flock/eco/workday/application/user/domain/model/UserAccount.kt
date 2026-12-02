package community.flock.eco.workday.application.user.domain.model

import java.io.Serializable
import java.time.LocalDateTime

// TODO: to sealed interface instead
// Serializable, as User is: the principal of a logged-in user holds the account it logged in with.
sealed class UserAccount(
    val internalId: Long,
    val userCode: String,
    val created: LocalDateTime,
) : Serializable
