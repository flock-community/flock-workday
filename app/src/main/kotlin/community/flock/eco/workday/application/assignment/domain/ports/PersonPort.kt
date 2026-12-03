package community.flock.eco.workday.application.assignment.domain.ports

import community.flock.eco.workday.application.assignment.domain.model.AssignmentPerson
import java.util.UUID

/** The persons of the person slice, as the assignment slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): AssignmentPerson?
}
