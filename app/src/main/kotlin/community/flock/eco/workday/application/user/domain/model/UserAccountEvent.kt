package community.flock.eco.workday.application.user.domain.model

import community.flock.eco.workday.application.common.domain.Event

abstract class UserAccountEvent(
    open val entity: UserAccount,
) : Event
