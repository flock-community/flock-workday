package community.flock.eco.workday.application.unassignedday.domain.ports

import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayPerson
import java.util.UUID

/** The persons of the person slice, as the unassignedday slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): UnassignedDayPerson?

    /** The person whose user has [userCode], if there is one. */
    fun findByUserCode(userCode: String): UnassignedDayPerson?

    /** The persons with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<UnassignedDayPerson>
}
