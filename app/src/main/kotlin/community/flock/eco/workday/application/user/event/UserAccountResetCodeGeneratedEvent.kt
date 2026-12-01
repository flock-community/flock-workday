package community.flock.eco.workday.application.user.event

import community.flock.eco.workday.application.user.model.UserAccountPassword

class UserAccountResetCodeGeneratedEvent(
    override val entity: UserAccountPassword,
) : UserAccountEvent(entity)
