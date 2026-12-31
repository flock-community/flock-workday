package community.flock.eco.workday.application.job.adapters.outbound.database

import community.flock.eco.workday.application.job.adapters.outbound.database.model.Job
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface JobRepository : JpaRepository<Job, Long> {
    /**
     * As [findAll], as a declared query: Spring Data does not support the `nullsLast` of a sort
     * in the criteria query it makes for [findAll].
     */
    @Query("SELECT j FROM Job j")
    fun findPage(pageable: Pageable): Page<Job>

    fun findByCode(code: String): Job?

    fun deleteByCode(code: String)
}
