package community.flock.eco.workday.application.client.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.adapters.outbound.database.model.AbstractCodeEntity
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import java.util.UUID

@Entity
@EntityListeners(EventEntityListeners::class)
class Client(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    val name: String,
) : AbstractCodeEntity(id, code)
