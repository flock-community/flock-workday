package community.flock.eco.workday.application.user.domain.model

class UserAccountResetCodeGeneratedEvent(
    override val entity: UserAccountPassword,
) : UserAccountEvent(entity)
