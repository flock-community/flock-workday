package community.flock.eco.workday.application.event.domain.ports

import community.flock.eco.workday.application.event.domain.model.EventPerson
import community.flock.eco.workday.application.event.domain.model.EventPersonName
import java.util.UUID

/** The persons of the person slice, as the event slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): EventPerson?

    /** The person whose user has [userCode], if there is one. */
    fun findByUserCode(userCode: String): EventPerson?

    /** The persons with one of [uuids]. */
    fun findByPersonCodeIdIn(uuids: List<UUID>): List<EventPerson>

    /** The names of the active persons. */
    fun findAllActiveNames(): List<EventPersonName>

    /** The persons with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<EventPerson>
}
