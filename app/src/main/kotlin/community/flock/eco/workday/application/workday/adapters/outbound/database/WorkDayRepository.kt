package community.flock.eco.workday.application.workday.adapters.outbound.database

import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.workday.adapters.outbound.database.model.WorkDay
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.Optional

@Repository
interface WorkDayRepository : JpaRepository<WorkDay, Long> {
    fun findByCode(code: String): Optional<WorkDay>

    fun deleteByCode(code: String)

    fun findAllByAssignmentIdIn(
        assignmentIds: Collection<Long>,
        pageable: Pageable,
    ): Page<WorkDay>

    fun findAllByStatus(status: Status): Iterable<WorkDay>

    @Query("SELECT it FROM WorkDay it LEFT JOIN FETCH it.days WHERE it.from <= :to AND (it.to is null OR it.to >= :from)")
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<WorkDay>

    @Query(
        """SELECT it
            FROM WorkDay it
            LEFT JOIN FETCH it.days
            WHERE it.from <= :to
            AND (it.to is null OR it.to >= :from)
            AND it.assignmentId IN :assignmentIds
        """,
    )
    fun findAllActiveByAssignments(
        from: LocalDate,
        to: LocalDate,
        assignmentIds: Collection<Long>,
    ): List<WorkDay>

    @Query(value = "SELECT COALESCE(SUM(w.hours), 0) FROM WorkDay w WHERE w.assignmentId = :assignmentId ")
    fun getTotalHoursByAssignmentId(
        @Param("assignmentId") assignmentId: Long,
    ): Int
}
