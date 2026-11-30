package community.flock.eco.workday.application.user

class UserAccountPasswordResetEvent(
    override val entity: UserAccountPassword,
) : UserAccountEvent(entity)
