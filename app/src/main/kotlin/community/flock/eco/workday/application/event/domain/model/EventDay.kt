package community.flock.eco.workday.application.event.domain.model

import community.flock.eco.workday.application.person.domain.model.Person
import java.math.BigDecimal
import java.time.LocalDate

/**
 * The attendance of [person] at an event: [hours] hours in total, with the hours of each day of the
 * event in [days]. A person may attend one event once per budget category.
 */
data class EventDay(
    val internalId: Long,
    val code: String,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
    val cost: BigDecimal?,
    // null falls back to the category derived from the type of the event; set per row to split a person across budgets.
    val budgetCategory: BudgetCategory?,
    val person: Person,
)
