package community.flock.eco.workday.application.event.domain.ports

import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonName
import java.time.LocalDate
import java.util.UUID

/** The persons of the person slice, as the event slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): Person?

    /** The persons with one of [uuids]. */
    fun findByPersonCodeIdIn(uuids: List<UUID>): List<Person>

    /** The names of the active persons. */
    fun findAllActiveNames(): List<PersonName>

    /** The names of the active persons with an internal contract that runs on [date]. */
    fun findAllActiveInternalNames(date: LocalDate): List<PersonName>
}
