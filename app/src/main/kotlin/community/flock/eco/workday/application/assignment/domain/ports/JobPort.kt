package community.flock.eco.workday.application.assignment.domain.ports

import community.flock.eco.workday.application.assignment.domain.model.AssignmentJob

/** The jobs of the job slice, as the assignment slice uses them. */
interface JobPort {
    /** The job with [code], if there is one. */
    fun findByCode(code: String): AssignmentJob?

    /** The jobs with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<AssignmentJob>
}
