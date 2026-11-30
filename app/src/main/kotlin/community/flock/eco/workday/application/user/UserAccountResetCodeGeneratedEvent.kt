package community.flock.eco.workday.application.user

class UserAccountResetCodeGeneratedEvent(
    override val entity: UserAccountPassword,
) : UserAccountEvent(entity)
