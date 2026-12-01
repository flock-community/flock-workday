package community.flock.eco.workday.application.user.event

import community.flock.eco.workday.application.common.domain.Event
import community.flock.eco.workday.application.user.model.UserAccount

abstract class UserAccountEvent(
    open val entity: UserAccount,
) : Event
