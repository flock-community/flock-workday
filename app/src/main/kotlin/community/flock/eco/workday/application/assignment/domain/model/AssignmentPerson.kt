package community.flock.eco.workday.application.assignment.domain.model

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** A person as the assignment slice knows it: who does the work. [userCode] is the code of the person's user, if they have one. */
data class AssignmentPerson(
    val internalId: Long,
    val uuid: UUID,
    val firstname: String,
    val lastname: String,
    val email: String,
    val position: String,
    val number: String?,
    val birthdate: LocalDate?,
    val joinDate: LocalDate?,
    val active: Boolean,
    val lastActiveAt: Instant?,
    val reminders: Boolean,
    val receiveEmail: Boolean,
    val shoeSize: String?,
    val shirtSize: String?,
    val googleDriveId: String?,
    val userCode: String?,
) {
    fun getFullName(): String = "$firstname $lastname"
}
