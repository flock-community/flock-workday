package community.flock.eco.workday.application.assignment.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.adapters.outbound.database.model.AbstractCodeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import java.time.LocalDate
import java.util.UUID

@Entity
@EntityListeners(EventEntityListeners::class)
data class Assignment(
    override val id: Long = 0,
    override val code: String = UUID.randomUUID().toString(),
    val role: String? = null,
    val from: LocalDate,
    val to: LocalDate?,
    val hourlyRate: Double,
    val hoursPerWeek: Int,
    // The client, person, project and job live in other slices: the assignment holds their internal ids only.
    @Column(name = "client_id")
    val clientId: Long,
    @Column(name = "person_id")
    val personId: Long,
    @Column(name = "project_id")
    val projectId: Long? = null,
    // Deleting the job sets it to null (the foreign key of db.changelog-058)
    @Column(name = "job_id")
    val jobId: Long? = null,
) : AbstractCodeEntity(id, code)
