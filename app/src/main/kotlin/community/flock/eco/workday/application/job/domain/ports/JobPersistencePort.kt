package community.flock.eco.workday.application.job.domain.ports

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.job.domain.model.Job

interface JobPersistencePort {
    fun findAll(pageable: Pageable): Page<Job>

    fun findByCode(code: String): Job?

    fun findAllByInternalIds(ids: Set<Long>): List<Job>

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): Job?

    /** Saves [job]; a new one has internal id 0. */
    fun save(job: Job): Job

    fun deleteByCode(code: String)
}
