package community.flock.eco.workday.application.contract.domain.model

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

    /** The number of days of this period on which [contract] runs; none for a contract that ends before it starts. */
    fun countDaysOf(contract: Contract): Long {
        val start = maxOf(from, contract.from)
        val end = contract.to?.let { minOf(to, it) } ?: to
        return maxOf(ChronoUnit.DAYS.between(start, end) + 1, 0)
    }

    companion object {
        fun of(yearMonth: YearMonth) = ContractPeriod(yearMonth.atDay(1), yearMonth.atEndOfMonth())
    }
}

/** Whether the contract runs on [date]. */
fun Contract.runsOn(date: LocalDate): Boolean = from <= date && (to?.let { it >= date } ?: true)

/** The leave hours of the contract for the days it runs in [period]: its yearly hours by the share of those days. */
fun InternalContract.leaveHoursIn(period: ContractPeriod): BigDecimal =
    (period.countDaysOf(this) * holidayHours).toBigDecimal().over(period)

/** The hack hours of the contract for the days it runs in [period]: its yearly budget by the share of those days. */
fun InternalContract.hackHoursIn(period: ContractPeriod): BigDecimal =
    (period.countDaysOf(this) * hackTimeBudget).toBigDecimal().over(period)

fun InternalContract.trainingHoursIn(period: ContractPeriod): BigDecimal =
    (period.countDaysOf(this) * trainingTimeBudget).toBigDecimal().over(period)

fun InternalContract.trainingMoneyIn(period: ContractPeriod): BigDecimal =
    trainingMoneyBudget.multiply(period.countDaysOf(this).toBigDecimal()).over(period)

private fun BigDecimal.over(period: ContractPeriod): BigDecimal = divide(period.countDays().toBigDecimal(), 10, RoundingMode.HALF_UP)
