package community.flock.eco.workday.application.user.adapters.outbound.database.model

import com.fasterxml.jackson.annotation.JsonIgnore
import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners

@Entity
@EntityListeners(EventEntityListeners::class)
class UserAccountPassword(
    id: Long = 0,
    user: User,
    @JsonIgnore
    val secret: String? = null,
    @JsonIgnore
    val resetCode: String? = null,
) : UserAccount(id, user)
