package community.flock.eco.workday.application.person.domain.ports

import community.flock.eco.workday.application.user.domain.model.User

/** The users of the user slice, as the person slice uses them. */
interface UserPort {
    /** The user with [code], if there is one. */
    fun findByCode(code: String): User?
}
