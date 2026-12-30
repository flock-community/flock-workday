package community.flock.eco.workday.application.job.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.adapters.outbound.database.model.AbstractCodeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/** A new assignment that is open; see the domain model for what the fields mean. */
@Entity
@EntityListeners(EventEntityListeners::class)
class Job(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    val title: String,
    @Column(length = 32768)
    val description: String,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val rate: Double? = null,
    // The client lives in another slice: the job holds its internal id only. Deleting the client
    // sets it to null (the foreign key of db.changelog-047).
    @Column(name = "client_id")
    val clientId: Long? = null,
    /** The reference number the client gives its request, such as SRQ177963. */
    val reference: String? = null,
    /** The moment candidates have to be offered by. */
    val deadline: Instant? = null,
    // The assignment and the CV live in other slices too, and deleting one sets its id to null
    // (the foreign keys of db.changelog-058).
    @Column(name = "assignment_id")
    val assignmentId: Long? = null,
    @Column(name = "cv_id")
    val cvId: Long? = null,
) : AbstractCodeEntity(id, code) {
    override fun toString(): String = "Job(id=$id, code=$code, title='$title')"
}
