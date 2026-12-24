package community.flock.eco.workday.application.unassignedday.domain.model

import java.util.UUID

/** A person as the unassignedday slice knows it: whose hours they are. [userCode] is the code of the person's user, if they have one. */
data class UnassignedDayPerson(
    val internalId: Long,
    val uuid: UUID,
    val firstname: String,
    val lastname: String,
    val email: String,
    val active: Boolean,
    val receiveEmail: Boolean,
    val userCode: String?,
) {
    fun getFullName(): String = "$firstname $lastname"
}
