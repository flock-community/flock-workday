package community.flock.eco.workday.application.user

import community.flock.eco.workday.domain.common.Event

abstract class UserAccountEvent(
    open val entity: UserAccount,
) : Event
