package community.flock.eco.workday.application.workday.domain.model

import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.common.domain.model.Approvable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import java.time.LocalDate
import java.util.UUID

/**
 * The hours worked on [assignment] from [from] up to and including [to], [hours] in total.
 * [days] holds the hours of each day of that period; when it is null the hours are spread
 * evenly. [sheets] are the time sheets uploaded with it.
 */
data class WorkDay(
    val internalId: Long,
    val code: String,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
    val assignment: Assignment,
    override val status: ApprovalStatus,
    val sheets: List<WorkDaySheet>,
) : Approvable<ApprovalStatus>

/** An uploaded time sheet: [file] is the id it has in the document storage. */
data class WorkDaySheet(
    val name: String,
    val file: UUID,
)
