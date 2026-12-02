package community.flock.eco.workday.application.project.adapters.outbound.database.model

import community.flock.eco.workday.application.common.event.EventEntityListeners
import community.flock.eco.workday.application.common.model.AbstractCodeEntity
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import java.util.UUID

@Entity
@EntityListeners(EventEntityListeners::class)
class Project(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    val name: String,
) : AbstractCodeEntity(id, code)
