package community.flock.eco.workday.application.assignment.domain.ports

import community.flock.eco.workday.application.assignment.domain.model.AssignmentProject

/** The projects of the project slice, as the assignment slice uses them. */
interface ProjectPort {
    /** The project with [code], if there is one. */
    fun findByCode(code: String): AssignmentProject?

    /** The projects with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<AssignmentProject>
}
