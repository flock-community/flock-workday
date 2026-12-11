package community.flock.eco.workday.application.job.domain.ports

import community.flock.eco.workday.application.job.domain.model.JobClient

/** The clients of the client slice, as the job slice uses them. */
interface ClientPort {
    /** The client with [code], if there is one. */
    fun findByCode(code: String): JobClient?

    /** The clients with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<JobClient>
}
