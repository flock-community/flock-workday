package community.flock.eco.workday.application.event.domain.model

import java.math.BigDecimal
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.UUID

data class EventForm(
    val description: String,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>,
    val costs: Double,
    val personIds: List<UUID>,
    // When non-empty, takes precedence over personIds as the source of truth for membership, hours and cost.
    val participants: List<EventDayInput> = emptyList(),
    val type: EventType,
) {
    /** Checks that the hours are not negative and that [days] covers the period and adds up to [hours]. */
    fun validate(): EventForm =
        apply {
            if (hours < 0) {
                error("Hours cannot have negative value")
            }
            if (days.any { it < 0 }) {
                error("Days cannot have negative value")
            }
            val daysBetween = ChronoUnit.DAYS.between(from, to) + 1
            if (days.size.toLong() != daysBetween) {
                error("amount of days ($daysBetween) not equal to period (${days.size})")
            }
            if (days.sum() != hours) {
                error("Total hour does not match")
            }
        }
}

data class EventDayInput(
    val personId: UUID,
    val hours: Double,
    val cost: BigDecimal? = null,
    // Per-day hours over the event's date range; when null the person inherits the event blueprint.
    val days: List<Double>? = null,
    val budgetCategory: BudgetCategory? = null,
)
