package community.flock.eco.workday.application.aggregation

import java.math.BigDecimal

data class AggregationLeaveDay(
    val name: String,
    val contractHours: BigDecimal,
    val plusHours: BigDecimal,
    val holidayHours: BigDecimal,
    val paidParentalLeaveHours: BigDecimal,
    val unpaidParentalLeaveHours: BigDecimal,
    val paidLeaveHours: BigDecimal,
)

data class PersonHolidayDetails(
    val name: String,
    val holidayHoursFromContract: BigDecimal,
    val plusHours: BigDecimal,
    val holidayHoursDone: BigDecimal,
    val holidayHoursApproved: BigDecimal,
    val holidayHoursRequested: BigDecimal,
) {
    // Initialised here rather than in an init block: the K-Mapper compiler plugin rewrites
    // assignments to a val, which breaks deferred initialisation.
    val totalHoursAvailable: BigDecimal = holidayHoursFromContract + plusHours
    val totalHoursUsed: BigDecimal = holidayHoursDone + holidayHoursApproved
    val totalHoursRemaining: BigDecimal = totalHoursAvailable - totalHoursUsed
}
