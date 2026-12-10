package community.flock.eco.workday.application.job.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.adapters.outbound.database.model.AbstractCodeEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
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
) : AbstractCodeEntity(id, code) {
    override fun toString(): String = "Job(id=$id, code=$code, title='$title')"
}
