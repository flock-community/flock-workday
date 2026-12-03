package community.flock.eco.workday.application.event.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.adapters.outbound.database.model.Day
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.ManyToOne
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

// Joined child of `day`: reuses `day_seq` and the shared `day_days` table — its
// migration must add only the `event_day` join row, not a sequence or collection table.
@Entity
@EntityListeners(EventEntityListeners::class)
class EventDay(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    from: LocalDate = LocalDate.now(),
    to: LocalDate = LocalDate.now(),
    hours: Double,
    days: MutableList<Double>? = null,
    var cost: BigDecimal? = null,
    // null falls back to the category derived from event.type; set per row to split a person across budgets.
    @Enumerated(EnumType.STRING)
    var budgetCategory: BudgetCategory? = null,
    // The person lives in the person slice: the attendance holds its internal id only.
    @Column(name = "person_id")
    val personId: Long,
    @ManyToOne
    val event: Event,
) : Day(id, code, from, to, hours, days)
