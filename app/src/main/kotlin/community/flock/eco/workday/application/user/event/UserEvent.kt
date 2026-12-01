package community.flock.eco.workday.application.user.event

import community.flock.eco.workday.application.common.domain.Event
import community.flock.eco.workday.application.user.model.User

abstract class UserEvent(
    open val entity: User,
) : Event
