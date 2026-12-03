package community.flock.eco.workday.application.workday.domain.ports

import community.flock.eco.workday.application.workday.domain.model.WorkDayAssignment

/** The assignments of the assignment slice, as the workday slice uses them. */
interface AssignmentPort {
    /** The assignment with [code], if there is one. */
    fun findByCode(code: String): WorkDayAssignment?
}
