package community.flock.eco.workday.application.cv.domain.ports

import community.flock.eco.workday.application.cv.domain.model.CvJob

/** The jobs of the job slice, as the cv slice uses them. */
interface JobPort {
    /** The job with [code], if there is one. */
    fun findByCode(code: String): CvJob?

    /** The jobs with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<CvJob>
}
