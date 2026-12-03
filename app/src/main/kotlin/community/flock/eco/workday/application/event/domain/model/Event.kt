package community.flock.eco.workday.application.event.domain.model

import community.flock.eco.workday.application.common.domain.model.hoursPerDay
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.util.UUID

/**
 * Something on [from] up to and including [to] that people attend, for [hours] hours by default, with
 * the hours of each day in [days]. [eventDays] holds who attends, for how many hours and at what cost.
 */
data class Event(
    val internalId: Long,
    val code: String,
    val description: String,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
    val costs: Double,
    val type: EventType,
    val eventDays: List<EventDay>,
) {
    val persons: List<EventPerson> get() = eventDays.map { it.person }.distinctBy { it.uuid }

    val budgetCategory: BudgetCategory?
        get() =
            when (type) {
                EventType.FLOCK_HACK_DAY -> BudgetCategory.HACK
                EventType.CONFERENCE -> BudgetCategory.TRAINING
                EventType.FLOCK_COMMUNITY_DAY, EventType.GENERAL_EVENT, EventType.PERIODIC_REVIEW -> null
            }

    fun hoursPerDay(): Map<LocalDate, BigDecimal> = hoursPerDay(from, to, hours, days)

    /** A new attendance of [person] at this event; it takes the hours and days of the event unless given. */
    fun eventDayFor(
        person: EventPerson,
        cost: BigDecimal? = null,
        hours: Double = this.hours,
        days: List<Double>? = this.days,
        budgetCategory: BudgetCategory? = null,
    ) = EventDay(
        internalId = 0,
        code = UUID.randomUUID().toString(),
        from = from,
        to = to,
        hours = hours,
        days = days,
        cost = cost,
        budgetCategory = budgetCategory,
        person = person,
    )

    /**
     * Splits the costs of the event over the attendances. Money lands only on non-HACK rows: HACK is
     * hours-only (no hack money budget), so its cost stays null and the event total splits across the
     * remaining rows. Without costs, or without such rows, the costs of those rows stay as they are.
     */
    fun rebalanceCosts(): Event {
        val moneyDays = eventDays.filterNot { it.isHack() }
        val total = costs.toBigDecimal()
        val costShares =
            if (total.signum() == 0 || moneyDays.isEmpty()) null else splitEvenly(total, moneyDays.size).iterator()
        return copy(
            eventDays =
                eventDays.map {
                    when {
                        it.isHack() -> it.copy(cost = null)
                        costShares != null -> it.copy(cost = costShares.next())
                        else -> it
                    }
                },
        )
    }

    private fun EventDay.isHack() = (budgetCategory ?: this@Event.budgetCategory) == BudgetCategory.HACK
}

/** [total] in [count] shares of whole cents that add up to it; the first shares get the cents that are left over. */
fun splitEvenly(
    total: BigDecimal,
    count: Int,
): List<BigDecimal> {
    if (count <= 0) return emptyList()
    val cents = total.movePointRight(2).setScale(0, RoundingMode.HALF_UP).toLong()
    val base = cents / count
    val remainder = (cents % count).toInt()
    return (0 until count).map { index ->
        BigDecimal.valueOf(base + if (index < remainder) 1L else 0L, 2)
    }
}
