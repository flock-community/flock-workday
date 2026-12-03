package community.flock.eco.workday.application.person.adapters.outbound.user

import community.flock.eco.workday.application.person.domain.model.PersonUser
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.kmapper.mapper

/** A user of the user slice as the person slice knows it. */
fun User.toPersonUser(): PersonUser = mapper()
