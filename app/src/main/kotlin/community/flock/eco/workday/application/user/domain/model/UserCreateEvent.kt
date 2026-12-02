package community.flock.eco.workday.application.user.domain.model

data class UserCreateEvent(
    override val entity: User,
) : UserEvent(entity)
