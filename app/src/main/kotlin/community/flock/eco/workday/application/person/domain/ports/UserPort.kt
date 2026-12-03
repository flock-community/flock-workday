package community.flock.eco.workday.application.person.domain.ports

import community.flock.eco.workday.application.person.domain.model.PersonUser

/** The users of the user slice, as the person slice uses them. */
interface UserPort {
    /** The user with [code], if there is one. */
    fun findByCode(code: String): PersonUser?

    /** The users with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<PersonUser>
}
