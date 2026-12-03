package community.flock.eco.workday.application.workday.domain.model

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** An assignment as the workday slice knows it: the work the hours are booked on. */
data class WorkDayAssignment(
    val internalId: Long,
    val code: String,
    val role: String?,
    val from: LocalDate,
    val to: LocalDate?,
    val hourlyRate: Double,
    val hoursPerWeek: Int,
    val client: WorkDayClient,
    val person: WorkDayPerson,
    val project: WorkDayProject?,
)

/** The client of the assignment a work day is booked on. */
data class WorkDayClient(
    val internalId: Long,
    val code: String,
    val name: String,
)

/** The project of the assignment a work day is booked on. */
data class WorkDayProject(
    val internalId: Long,
    val code: String,
    val name: String,
)

/** The person who did the work. [userCode] is the code of the person's user, if they have one. */
data class WorkDayPerson(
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
