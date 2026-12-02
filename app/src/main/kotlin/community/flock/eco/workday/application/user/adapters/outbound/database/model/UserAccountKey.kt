package community.flock.eco.workday.application.user.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners

@Entity
@EntityListeners(EventEntityListeners::class)
class UserAccountKey(
    id: Long = 0,
    user: User,
    val key: String,
    val label: String?,
) : UserAccount(id, user)
