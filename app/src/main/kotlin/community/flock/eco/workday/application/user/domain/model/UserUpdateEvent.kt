package community.flock.eco.workday.application.user.domain.model

data class UserUpdateEvent(
    override val entity: User,
) : UserEvent(entity)
