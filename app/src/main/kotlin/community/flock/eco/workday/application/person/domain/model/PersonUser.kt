package community.flock.eco.workday.application.person.domain.model

import java.time.LocalDateTime

/** The user a person logs in as, as the person slice knows it: without its accounts. */
data class PersonUser(
    val internalId: Long,
    val code: String,
    val name: String?,
    val email: String,
    val enabled: Boolean,
    val authorities: Set<String>,
    val created: LocalDateTime?,
)
