package community.flock.eco.workday.application.assignment.adapters.outbound.database.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import community.flock.eco.workday.application.client.adapters.outbound.database.model.Client
import community.flock.eco.workday.application.common.event.EventEntityListeners
import community.flock.eco.workday.application.common.model.AbstractCodeEntity
import community.flock.eco.workday.application.common.model.Hourly
import community.flock.eco.workday.application.common.model.Period
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import community.flock.eco.workday.application.project.adapters.outbound.database.model.Project
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.ManyToOne
import java.time.LocalDate
import java.util.UUID

@Entity
@EntityListeners(EventEntityListeners::class)
data class Assignment(
    override val id: Long = 0,
    override val code: String = UUID.randomUUID().toString(),
    val role: String? = null,
    override val from: LocalDate,
    override val to: LocalDate?,
    override val hourlyRate: Double,
    override val hoursPerWeek: Int,
    @ManyToOne
    val client: Client,
    @ManyToOne
    val person: Person,
    @ManyToOne
    @JsonIgnoreProperties("assignments")
    val project: Project? = null,
) : AbstractCodeEntity(id, code),
    Hourly,
    Period
