package community.flock.eco.workday.application.email.domain.ports

import community.flock.eco.workday.application.person.domain.model.Person
import java.util.UUID

/** The persons of the person slice, as the email slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): Person?
}
