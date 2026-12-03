package community.flock.eco.workday.application.common.domain.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * The hours on each date of a period of [hours] hours in total. [days] holds the hours of each day;
 * when it is null, or does not cover the period, the hours are spread evenly over all days.
 */
fun hoursPerDay(
    from: LocalDate,
    to: LocalDate,
    hours: Double,
    days: List<Double>?,
): Map<LocalDate, BigDecimal> {
    val daysBetween = ChronoUnit.DAYS.between(from, to)
    val dateRange = (0..daysBetween).map { from.plusDays(it) }
    // days can round-trip shorter than the range; an even spread then avoids an out-of-bounds index
    val positionalDays = days?.takeIf { it.size == dateRange.size }
    val evenHoursPerDay =
        hours
            .toBigDecimal()
            .divide((daysBetween + 1).toBigDecimal(), 100, RoundingMode.HALF_UP)
    return dateRange
        .mapIndexed { index, localDate ->
            localDate to (positionalDays?.get(index)?.toBigDecimal() ?: evenHoursPerDay)
        }.toMap()
}
