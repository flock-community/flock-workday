package community.flock.eco.workday.application.user

class UserAccountNewPasswordEvent(
    override val entity: UserAccountPassword,
) : UserAccountEvent(entity)
