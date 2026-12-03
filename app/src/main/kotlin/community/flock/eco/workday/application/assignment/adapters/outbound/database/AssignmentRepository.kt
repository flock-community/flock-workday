package community.flock.eco.workday.application.assignment.adapters.outbound.database

import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.Optional

@Repository
interface AssignmentRepository : JpaRepository<Assignment, Long> {
    fun findByCode(code: String): Optional<Assignment>

    fun findAllByPersonId(
        personId: Long,
        page: Pageable,
    ): Page<Assignment>

    fun deleteByCode(code: String)

    fun findAllByToAfterOrToNull(
        to: LocalDate,
        page: Pageable,
    ): Page<Assignment>

    fun findAllByProjectId(
        projectId: Long,
        page: Pageable,
    ): Page<Assignment>

    @Query("SELECT a FROM Assignment a WHERE a.from <= :to AND (a.to is null OR a.to >= :from)")
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Assignment>

    @Query("SELECT a FROM Assignment a WHERE a.from <= :to AND (a.to is null OR a.to >= :from) AND a.personId = :personId")
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personId: Long,
    ): List<Assignment>
}
