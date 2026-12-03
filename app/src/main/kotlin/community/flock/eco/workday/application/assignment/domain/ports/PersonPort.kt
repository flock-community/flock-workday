package community.flock.eco.workday.application.assignment.domain.ports

import community.flock.eco.workday.application.assignment.domain.model.AssignmentPerson
import java.util.UUID

/** The persons of the person slice, as the assignment slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): AssignmentPerson?

    /** The person whose user has [userCode], if there is one. */
    fun findByUserCode(userCode: String): AssignmentPerson?

    /** The persons with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<AssignmentPerson>
}
