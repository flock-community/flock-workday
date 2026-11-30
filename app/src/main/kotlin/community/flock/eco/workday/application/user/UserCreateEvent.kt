package community.flock.eco.workday.application.user

data class UserCreateEvent(
    override val entity: User,
) : UserEvent(entity)
