package community.flock.eco.workday.application.leaveday.domain.ports

import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayPerson
import java.util.UUID

/** The persons of the person slice, as the leaveday slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): LeaveDayPerson?

    /** The person whose user has [userCode], if there is one. */
    fun findByUserCode(userCode: String): LeaveDayPerson?

    /** The persons with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<LeaveDayPerson>
}
