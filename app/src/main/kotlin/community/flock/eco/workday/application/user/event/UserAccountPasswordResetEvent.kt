package community.flock.eco.workday.application.user.event

import community.flock.eco.workday.application.user.model.UserAccountPassword

class UserAccountPasswordResetEvent(
    override val entity: UserAccountPassword,
) : UserAccountEvent(entity)
