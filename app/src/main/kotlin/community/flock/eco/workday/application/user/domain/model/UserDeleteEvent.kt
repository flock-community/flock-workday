package community.flock.eco.workday.application.user.domain.model

data class UserDeleteEvent(
    override val entity: User,
) : UserEvent(entity)
