package community.flock.eco.workday.application.aggregation.domain.model

/** The hours someone did not work on one day, by the reason why. */
data class NonProductiveHours(
    val sickHours: Double,
    val holidayHours: Double,
    val paidParentalLeaveHours: Double,
    val unpaidParentalLeaveHours: Double,
    val paidLeaveHours: Double,
    val unassignedHours: Double,
)
