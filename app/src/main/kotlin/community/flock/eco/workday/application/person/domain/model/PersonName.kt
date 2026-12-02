package community.flock.eco.workday.application.person.domain.model

import java.util.UUID

/** Who a person is and what they are called, for lists that need no more than that. */
data class PersonName(
    val internalId: Long,
    val uuid: UUID,
    val firstname: String,
    val lastname: String,
)
