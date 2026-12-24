package community.flock.eco.workday.application.unassignedday.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.adapters.outbound.database.model.Day
import community.flock.eco.workday.application.common.domain.model.Status
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import java.time.LocalDate
import java.util.UUID

// Joined child of `day`: reuses `day_seq` and the shared `day_days` table, like the event days.
@Entity
@EntityListeners(EventEntityListeners::class)
class UnassignedDay(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    from: LocalDate = LocalDate.now(),
    to: LocalDate = LocalDate.now(),
    hours: Double,
    days: MutableList<Double>? = null,
    val description: String? = null,
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: Status,
    // The person lives in the person slice: the entity holds its internal id only.
    @Column(name = "person_id", nullable = false)
    val personId: Long,
) : Day(id, code, from, to, hours, days)
