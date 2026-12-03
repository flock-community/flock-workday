package community.flock.eco.workday.application.event.domain.model

import java.util.UUID

/** Who a person is and what they are called, for the periodic reviews. */
data class EventPersonName(
    val internalId: Long,
    val uuid: UUID,
    val firstname: String,
    val lastname: String,
)
