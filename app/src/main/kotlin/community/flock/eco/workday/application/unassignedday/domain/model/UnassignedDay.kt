package community.flock.eco.workday.application.unassignedday.domain.model

import community.flock.eco.workday.application.common.domain.model.Approvable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import java.time.LocalDate

/**
 * Hours of [person] that went to no assignment and are no leave, sickness or event either, such as
 * the time between two jobs: [hours] in total from [from] up to and including [to]. [days] holds the
 * hours of each day of that period; when it is null the hours are spread evenly.
 */
data class UnassignedDay(
    val internalId: Long,
    val code: String,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
    val description: String?,
    override val status: ApprovalStatus,
    val person: UnassignedDayPerson,
) : Approvable<ApprovalStatus>
