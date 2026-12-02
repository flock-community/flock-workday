package community.flock.eco.workday.application.user.domain.model

class UserAccountNewPasswordEvent(
    override val entity: UserAccountPassword,
) : UserAccountEvent(entity)
