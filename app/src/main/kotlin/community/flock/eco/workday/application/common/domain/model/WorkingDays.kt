package community.flock.eco.workday.application.common.domain.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** The dates from [from] up to and including [to]; none when [to] is before [from]. */
fun dateRange(
    from: LocalDate,
    to: LocalDate,
): List<LocalDate> = (0..ChronoUnit.DAYS.between(from, to)).map { from.plusDays(it) }

fun YearMonth.toDateRange(): List<LocalDate> = dateRange(atDay(1), atEndOfMonth())

/** Monday up to and including Friday; public holidays are not known here and count as working days. */
fun LocalDate.isWorkingDay(): Boolean = dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY

fun countWorkDaysInPeriod(
    from: LocalDate,
    to: LocalDate,
): Int = dateRange(from, to).count { it.isWorkingDay() }

fun YearMonth.countWorkDaysInMonth(): Int = countWorkDaysInPeriod(atDay(1), atEndOfMonth())

/**
 * The hours on each date of a period of [hours] hours in total, as the reports count them. [days] holds
 * the hours of each day; when it is null, or does not cover the period, the hours are spread evenly over
 * the working days of the period and the other days get none.
 *
 * A period without [days] and without a working day cannot be spread: that fails with an
 * [ArithmeticException], as it always did.
 */
fun workingDayHoursPerDay(
    from: LocalDate,
    to: LocalDate,
    hours: Double,
    days: List<Double>?,
): Map<LocalDate, BigDecimal> {
    val dateRange = dateRange(from, to)
    // days can round-trip shorter than the range; a spread then avoids an out-of-bounds index
    val positionalDays = days?.takeIf { it.size == dateRange.size }
    return if (positionalDays == null) {
        val workingDaysCount = BigDecimal(countWorkDaysInPeriod(from, to))
        // BigDecimal(hours), not hours.toBigDecimal(): the exact binary value of the double, cut off at
        // ten decimals by the division. Kept, so that the totals stay what they were to the last digit.
        val hoursADay = BigDecimal(hours).divide(workingDaysCount, 10, RoundingMode.HALF_UP)
        dateRange.associateWith { if (it.isWorkingDay()) hoursADay else BigDecimal("0.0") }
    } else {
        dateRange.mapIndexed { index, date -> date to positionalDays[index].toBigDecimal() }.toMap()
    }
}

/**
 * [workingDayHoursPerDay] for each date from [periodStart] up to and including [periodEnd]; a date outside
 * of [from] and [to] has no hours.
 */
fun workingDayHoursPerDayInPeriod(
    from: LocalDate,
    to: LocalDate,
    hours: Double,
    days: List<Double>?,
    periodStart: LocalDate,
    periodEnd: LocalDate,
): Map<LocalDate, BigDecimal> {
    val perDay = workingDayHoursPerDay(from, to, hours, days)
    return dateRange(periodStart, periodEnd).associateWith { perDay[it] ?: BigDecimal("0.0") }
}
