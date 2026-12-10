package community.flock.eco.workday.application.job.adapters.outbound.database

import community.flock.eco.workday.application.job.adapters.outbound.database.model.Job
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface JobRepository : JpaRepository<Job, Long> {
    fun findByCode(code: String): Job?

    fun deleteByCode(code: String)
}
