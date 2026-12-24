package community.flock.eco.workday.application.unassignedhours.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.adapters.outbound.database.model.Day
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import java.time.LocalDate
import java.util.UUID

// Joined child of `day`: reuses `day_seq` and the shared `day_days` table, like the event days.
@Entity
@EntityListeners(EventEntityListeners::class)
class UnassignedHours(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    from: LocalDate = LocalDate.now(),
    to: LocalDate = LocalDate.now(),
    hours: Double,
    days: MutableList<Double>? = null,
    val description: String? = null,
    // The person lives in the person slice: the entity holds its internal id only.
    @Column(name = "person_id", nullable = false)
    val personId: Long,
) : Day(id, code, from, to, hours, days)
