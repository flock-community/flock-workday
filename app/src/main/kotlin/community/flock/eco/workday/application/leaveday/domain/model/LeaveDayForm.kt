package community.flock.eco.workday.application.leaveday.domain.model

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.UUID

data class LeaveDayForm(
    val description: String,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
    val status: ApprovalStatus = ApprovalStatus.REQUESTED,
    val type: LeaveDayType = LeaveDayType.HOLIDAY,
    val personId: UUID,
) {
    /** Checks that the hours are not negative and that [days], when given, covers the period and adds up to [hours]. */
    fun validate(): LeaveDayForm =
        apply {
            if (hours < 0) {
                error("Hours cannot have negative value")
            }
            if (days?.any { it < 0 } == true) {
                error("Days cannot have negative value")
            }
            val daysBetween = ChronoUnit.DAYS.between(from, to) + 1
            if (days != null) {
                if (days.size.toLong() != daysBetween) {
                    error("amount of days ($daysBetween) not equal to period (${days.size})")
                }
                if (days.sum() != hours) {
                    error("Total hour does not match")
                }
            }
        }
}
