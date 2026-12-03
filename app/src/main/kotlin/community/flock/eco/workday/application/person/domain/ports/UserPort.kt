package community.flock.eco.workday.application.person.domain.ports

import community.flock.eco.workday.application.person.domain.model.PersonUser

/** The users of the user slice, as the person slice uses them. */
interface UserPort {
    /** The user with [code], if there is one. */
    fun findByCode(code: String): PersonUser?
}
