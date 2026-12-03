package community.flock.eco.workday.application.workday.adapters.outbound.database.model

import com.fasterxml.jackson.annotation.JsonTypeInfo
import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.adapters.outbound.database.model.Day
import community.flock.eco.workday.application.common.domain.model.Status
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import java.time.LocalDate
import java.util.UUID

@Entity
@EntityListeners(EventEntityListeners::class)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
class WorkDay(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    from: LocalDate = LocalDate.now(),
    to: LocalDate = LocalDate.now(),
    hours: Double,
    days: MutableList<Double>? = null,
    // The assignment lives in the assignment slice: the work day holds its internal id only.
    @Column(name = "assignment_id")
    val assignmentId: Long,
    @Enumerated(EnumType.STRING)
    val status: Status,
    @ElementCollection(fetch = FetchType.EAGER)
    val sheets: List<WorkDaySheet>,
) : Day(id, code, from, to, hours, days)
