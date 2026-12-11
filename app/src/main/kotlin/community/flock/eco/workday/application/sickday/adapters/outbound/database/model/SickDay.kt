package community.flock.eco.workday.application.sickday.adapters.outbound.database.model

import com.fasterxml.jackson.annotation.JsonTypeInfo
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

@Entity
@EntityListeners(EventEntityListeners::class)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
class SickDay(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    from: LocalDate = LocalDate.now(),
    to: LocalDate = LocalDate.now(),
    hours: Double,
    days: MutableList<Double>? = null,
    val description: String? = null,
    @Enumerated(EnumType.STRING)
    val status: Status,
    // The person lives in the person slice: the entity holds its internal id only. The column
    // lacks NOT NULL, like the others of sick_day.
    @Column(name = "person_id")
    val personId: Long?,
) : Day(id, code, from, to, hours, days)
