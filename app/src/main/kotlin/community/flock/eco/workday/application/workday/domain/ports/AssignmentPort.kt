package community.flock.eco.workday.application.workday.domain.ports

import community.flock.eco.workday.application.workday.domain.model.WorkDayAssignment
import java.util.UUID

/** The assignments of the assignment slice, as the workday slice uses them. */
interface AssignmentPort {
    /** The assignment with [code], if there is one. */
    fun findByCode(code: String): WorkDayAssignment?

    /** The assignments with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<WorkDayAssignment>

    /** The assignments of the person with [personUuid]. */
    fun findAllByPersonUuid(personUuid: UUID): List<WorkDayAssignment>

    /** The assignments of the person behind the user with [userCode]. */
    fun findAllByPersonUserCode(userCode: String): List<WorkDayAssignment>
}
