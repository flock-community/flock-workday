package community.flock.eco.workday.application.cv.domain.ports

import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonPhoto
import java.util.UUID

/** The persons of the person slice, as the cv slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): Person?

    /** The photo of [person], if it has one. */
    fun findPhoto(person: Person): PersonPhoto?
}
