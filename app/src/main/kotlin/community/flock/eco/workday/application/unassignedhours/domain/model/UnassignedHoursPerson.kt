package community.flock.eco.workday.application.unassignedhours.domain.model

import java.util.UUID

/** A person as the unassignedhours slice knows it: whose hours they are. [userCode] is the code of the person's user, if they have one. */
data class UnassignedHoursPerson(
    val internalId: Long,
    val uuid: UUID,
    val firstname: String,
    val lastname: String,
    val active: Boolean,
    val userCode: String?,
)
