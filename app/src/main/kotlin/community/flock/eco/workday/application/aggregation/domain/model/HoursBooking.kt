package community.flock.eco.workday.application.aggregation.domain.model

import community.flock.eco.workday.application.common.domain.model.dateRange
import community.flock.eco.workday.application.common.domain.model.workingDayHoursPerDayInPeriod
import community.flock.eco.workday.application.event.domain.model.EventDay
import community.flock.eco.workday.application.event.domain.model.hoursPerDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

/**
 * The hours of a work day, leave day, sick day or attendance of an event: [hours] in total from [from]
 * up to and including [to], with the hours of each day in [days] when they were filled in.
 *
 * The reports spread hours without [days] in two ways, and which report uses which is kept as it was:
 * [hoursPerDayInPeriod] spreads them over the working days, [hoursPerDay] over all days.
 */
data class HoursBooking(
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
) {
    /** The hours on each date from [periodStart] up to and including [periodEnd], spread over working days. */
    fun hoursPerDayInPeriod(
        periodStart: LocalDate,
        periodEnd: LocalDate,
    ): Map<LocalDate, BigDecimal> = workingDayHoursPerDayInPeriod(from, to, hours, days, periodStart, periodEnd)

    /** The hours on each date of the booking, spread evenly over all its days, weekends included. */
    fun hoursPerDay(): Map<LocalDate, BigDecimal> = hoursPerDay(from, to, hours, days)

    /** The hours between [periodStart] and [periodEnd], of the even spread of [hoursPerDay]. */
    fun totalHoursInPeriod(
        periodStart: LocalDate,
        periodEnd: LocalDate,
    ): BigDecimal {
        val hours = hoursPerDay()
        return dateRange(periodStart, periodEnd).mapNotNull { hours[it] }.sum()
    }

    fun totalHoursInPeriod(yearMonth: YearMonth): BigDecimal = totalHoursInPeriod(yearMonth.atDay(1), yearMonth.atEndOfMonth())

    fun inRange(date: LocalDate): Boolean = from <= date && to >= date
}

fun WorkDay.booking() = HoursBooking(from, to, hours, days)

fun LeaveDay.booking() = HoursBooking(from, to, hours, days)

fun EventDay.booking() = HoursBooking(from, to, hours, days)

/**
 * Every sick day that was saved has a period. One without cannot be reported on: that fails, as it
 * did when the reports read the period straight from the database.
 */
fun SickDay.booking() =
    HoursBooking(
        from = checkNotNull(from) { "Sick day $code has no start" },
        to = checkNotNull(to) { "Sick day $code has no end" },
        hours = hours,
        days = days,
    )

/** The hours between [from] and [to] of all these bookings together, spread over working days. */
fun List<HoursBooking>.totalHoursInPeriod(
    from: LocalDate,
    to: LocalDate,
): BigDecimal =
    map { booking ->
        booking
            .hoursPerDayInPeriod(from, to)
            .map { it.value }
            .sum()
    }.sum()

/** What the hours on these dates bring in at [hourlyRate]. */
fun Map<LocalDate, BigDecimal>.calculateRevenue(hourlyRate: Double): BigDecimal =
    map { it.value.multiply(BigDecimal("$hourlyRate")) }
        .sum()

/** The revenue of the hours of the work day between [from] and [to], at the rate of its assignment. */
fun WorkDay.totalRevenueInPeriod(
    from: LocalDate,
    to: LocalDate,
): BigDecimal =
    booking()
        .hoursPerDayInPeriod(from, to)
        .calculateRevenue(assignment.hourlyRate)

fun WorkDay.totalRevenueInPeriod(yearMonth: YearMonth): BigDecimal = totalRevenueInPeriod(yearMonth.atDay(1), yearMonth.atEndOfMonth())

/** The sum, starting from zero without decimals: the scale of the result is that of the widest term. */
fun Iterable<BigDecimal>.sum(): BigDecimal = fold(BigDecimal.ZERO) { acc, cur -> acc + cur }
