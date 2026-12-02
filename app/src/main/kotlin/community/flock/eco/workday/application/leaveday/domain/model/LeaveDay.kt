package community.flock.eco.workday.application.leaveday.domain.model

import community.flock.eco.workday.application.common.domain.model.Approvable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.person.domain.model.Person
import java.time.LocalDate

/**
 * Leave of [person] from [from] up to and including [to], for [hours] hours in total. [days]
 * holds the hours of each day of that period; when it is null the hours are spread evenly.
 */
data class LeaveDay(
    val internalId: Long,
    val code: String,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
    val description: String,
    val type: LeaveDayType,
    override val status: ApprovalStatus,
    val person: Person,
) : Approvable<ApprovalStatus>
