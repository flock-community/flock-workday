package community.flock.eco.workday.application.budget.domain.model

import java.math.BigDecimal
import java.time.LocalDate

/** What a person may spend in a year on hack days and training, what is used of it, and on which events. */
data class PersonBudgetSummary(
    val hackTimeBudget: PersonBudgetItem,
    val trainingTimeBudget: PersonBudgetItem,
    val trainingMoneyBudget: PersonBudgetItem,
    val events: List<PersonBudgetEvent>,
)

data class PersonBudgetEvent(
    val eventCode: String,
    val description: String,
    val from: LocalDate,
    val hours: Double,
    val cost: BigDecimal?,
    val category: BudgetCategory,
    // Set when the person missed this hack day but it still counts against their budget.
    val absence: AbsenceReason? = null,
)

data class PersonBudgetItem(
    val budget: BigDecimal,
    val used: BigDecimal,
) {
    val available: BigDecimal get() = budget - used
}
