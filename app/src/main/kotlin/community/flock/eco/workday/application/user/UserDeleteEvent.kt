package community.flock.eco.workday.application.user

data class UserDeleteEvent(
    override val entity: User,
) : UserEvent(entity)
