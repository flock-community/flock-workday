package community.flock.eco.workday.application.common.domain.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** A period of whole days, [from] up to and including [to], that a yearly budget or a monthly amount is taken over. */
data class ContractPeriod(
    val from: LocalDate,
    val to: LocalDate,
) {
    fun countDays(): Long = ChronoUnit.DAYS.between(from, to) + 1

    /**
     * The number of days of this period on which something runs that runs from [runsFrom] up to and
     * including [runsTo] (open-ended when null); none for something that ends before it starts.
     */
    fun countDaysOf(
        runsFrom: LocalDate,
        runsTo: LocalDate?,
    ): Long {
        val start = maxOf(from, runsFrom)
        val end = runsTo?.let { minOf(to, it) } ?: to
        return maxOf(ChronoUnit.DAYS.between(start, end) + 1, 0)
    }

    /**
     * The share of [amount] (a yearly budget) for the days of this period on which something runs that
     * runs from [runsFrom] up to and including [runsTo]: [amount] times those days, over the days of the period.
     */
    fun shareOf(
        amount: BigDecimal,
        runsFrom: LocalDate,
        runsTo: LocalDate?,
    ): BigDecimal =
        amount
            .multiply(countDaysOf(runsFrom, runsTo).toBigDecimal())
            .divide(countDays().toBigDecimal(), 10, RoundingMode.HALF_UP)

    companion object {
        fun of(yearMonth: YearMonth) = ContractPeriod(yearMonth.atDay(1), yearMonth.atEndOfMonth())
    }
}

/** Whether something that runs from [from] up to and including [to] (open-ended when null) runs on [date]. */
fun runsOn(
    from: LocalDate,
    to: LocalDate?,
    date: LocalDate,
): Boolean = from <= date && (to?.let { it >= date } ?: true)
