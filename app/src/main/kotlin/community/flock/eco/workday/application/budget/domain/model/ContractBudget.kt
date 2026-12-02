package community.flock.eco.workday.application.budget.domain.model

import community.flock.eco.workday.application.contract.domain.model.InternalContract
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** A period of whole days, [from] up to and including [to], that a yearly budget is taken over. */
data class BudgetPeriod(
    val from: LocalDate,
    val to: LocalDate,
) {
    fun countDays(): Long = ChronoUnit.DAYS.between(from, to) + 1

    /** The number of days of this period on which [contract] runs. */
    fun countDaysOf(contract: InternalContract): Long {
        val start = maxOf(from, contract.from)
        val end = contract.to?.let { minOf(to, it) } ?: to
        return maxOf(ChronoUnit.DAYS.between(start, end) + 1, 0)
    }
}

/** The hack hours of the contract for the days it runs in [period]: its yearly budget by the share of those days. */
fun InternalContract.hackHoursIn(period: BudgetPeriod): BigDecimal = (period.countDaysOf(this) * hackTimeBudget).toBigDecimal().over(period)

fun InternalContract.trainingHoursIn(period: BudgetPeriod): BigDecimal =
    (period.countDaysOf(this) * trainingTimeBudget).toBigDecimal().over(period)

fun InternalContract.trainingMoneyIn(period: BudgetPeriod): BigDecimal =
    trainingMoneyBudget.multiply(period.countDaysOf(this).toBigDecimal()).over(period)

private fun BigDecimal.over(period: BudgetPeriod): BigDecimal = divide(period.countDays().toBigDecimal(), 10, RoundingMode.HALF_UP)
