package community.flock.eco.workday.application.budget.domain.model

import community.flock.eco.workday.application.common.domain.model.ContractPeriod
import java.math.BigDecimal
import java.time.LocalDate

/** The yearly budget an event attendance counts against. */
enum class BudgetCategory {
    HACK,
    TRAINING,
}

/** Why a hack day someone did not attend still counts against their hack budget. */
enum class AbsenceReason {
    HOLIDAY,
    SICK,
}

/**
 * An internal contract as the budget slice knows it: the yearly hack and training budgets it gives
 * from [from] up to and including [to] (open-ended when null).
 */
data class BudgetContract(
    val from: LocalDate,
    val to: LocalDate?,
    val hackTimeBudget: Int,
    val trainingTimeBudget: Int,
    val trainingMoneyBudget: BigDecimal,
) {
    /** The hack hours of the contract for the days it runs in [period]: its yearly budget by the share of those days. */
    fun hackHoursIn(period: ContractPeriod): BigDecimal = period.shareOf(hackTimeBudget.toBigDecimal(), from, to)

    fun trainingHoursIn(period: ContractPeriod): BigDecimal = period.shareOf(trainingTimeBudget.toBigDecimal(), from, to)

    fun trainingMoneyIn(period: ContractPeriod): BigDecimal = period.shareOf(trainingMoneyBudget, from, to)
}

/**
 * Someone's attendance at an event, from [from] up to and including [to], as the budget slice knows it.
 * [category] is the budget it counts against, if any.
 */
data class BudgetAttendance(
    val eventCode: String,
    val eventDescription: String,
    val eventFrom: LocalDate,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val cost: BigDecimal?,
    val category: BudgetCategory?,
)

/** A hack day someone missed on [date] through holiday or sickness, as the budget slice knows it. */
data class MissedHackDay(
    val eventCode: String,
    val eventDescription: String,
    val date: LocalDate,
    val holidayHours: BigDecimal,
    val sickHours: BigDecimal,
)
