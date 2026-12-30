package community.flock.eco.workday.application.job.domain.ports

import community.flock.eco.workday.application.job.domain.model.JobCv

/** The CVs of the cv slice, as the job slice uses them. */
interface CvPort {
    /** The CV with [code], if there is one. */
    fun findByCode(code: String): JobCv?

    /** The CVs with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<JobCv>
}
