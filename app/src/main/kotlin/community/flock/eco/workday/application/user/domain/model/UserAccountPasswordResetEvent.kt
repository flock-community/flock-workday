package community.flock.eco.workday.application.user.domain.model

class UserAccountPasswordResetEvent(
    override val entity: UserAccountPassword,
) : UserAccountEvent(entity)
