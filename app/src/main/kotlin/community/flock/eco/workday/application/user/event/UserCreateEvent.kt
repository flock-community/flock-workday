package community.flock.eco.workday.application.user.event

import community.flock.eco.workday.application.user.model.User

data class UserCreateEvent(
    override val entity: User,
) : UserEvent(entity)
