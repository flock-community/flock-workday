package community.flock.eco.workday.application.client

import community.flock.eco.workday.application.common.AbstractCodeEntity
import community.flock.eco.workday.application.common.EventEntityListeners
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
