package community.flock.eco.workday.application.user

data class UserUpdateEvent(
    override val entity: User,
) : UserEvent(entity)
