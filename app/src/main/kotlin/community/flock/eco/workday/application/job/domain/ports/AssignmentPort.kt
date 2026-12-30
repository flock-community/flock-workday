package community.flock.eco.workday.application.job.domain.ports

import community.flock.eco.workday.application.job.domain.model.JobAssignment

/** The assignments of the assignment slice, as the job slice uses them. */
interface AssignmentPort {
    /** The assignment with [code], if there is one. */
    fun findByCode(code: String): JobAssignment?

    /** The assignments with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<JobAssignment>
}
