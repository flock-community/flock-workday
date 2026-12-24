package community.flock.eco.workday.application.unassignedday.domain.model

import community.flock.eco.workday.application.common.domain.model.Approvable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.UUID

data class UnassignedDayForm(
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
    val description: String? = null,
    override val status: ApprovalStatus = ApprovalStatus.REQUESTED,
    val personId: UUID,
) : Approvable<ApprovalStatus> {
    /** Checks the period, that the hours are not negative and that [days], when given, covers the period and adds up to [hours]. */
    fun validate(): UnassignedDayForm =
        apply {
            if (to < from) {
                error("The period cannot end before it starts")
            }
            if (hours < 0) {
                error("Hours cannot have negative value")
            }
            if (days != null) {
                if (days.any { it < 0 }) {
                    error("Days cannot have negative value")
                }
                val daysBetween = ChronoUnit.DAYS.between(from, to) + 1
                if (days.size.toLong() != daysBetween) {
                    error("amount of days (${days.size}) not equal to period ($daysBetween)")
                }
                if (days.sum() != hours) {
                    error("Total hour does not match")
                }
            }
        }
}
