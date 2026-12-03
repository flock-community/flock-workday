package community.flock.eco.workday.application.leaveday.domain.ports

import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayPerson
import java.util.UUID

/** The persons of the person slice, as the leaveday slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): LeaveDayPerson?
}
