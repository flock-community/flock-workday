package community.flock.eco.workday.application.leaveday.domain.model

import java.util.UUID

/** A person as the leaveday slice knows it: who the leave is of. [userCode] is the code of the person's user, if they have one. */
data class LeaveDayPerson(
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
