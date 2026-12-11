package community.flock.eco.workday.application.leaveday.adapters.outbound.database

import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDay
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDayType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.Optional

@Repository
interface LeaveDayRepository : JpaRepository<LeaveDay, Long> {
    fun findByCode(code: String): Optional<LeaveDay>

    fun findAllByPersonId(
        personId: Long,
        pageable: Pageable,
    ): Page<LeaveDay>

    fun findAllByStatus(status: Status): Iterable<LeaveDay>

    fun findAllByStatusInAndType(
        statuses: Collection<Status>,
        type: LeaveDayType,
    ): Iterable<LeaveDay>

    @Query("SELECT h FROM LeaveDay h LEFT JOIN FETCH h.days WHERE h.from <= :to AND (h.to is null OR h.to >= :from)")
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<LeaveDay>

    @Query(
        """SELECT h
            FROM LeaveDay h
            LEFT JOIN FETCH h.days
            WHERE h.from <= :to
            AND (h.to is null OR h.to >= :from)
            AND h.personId = :personId
        """,
    )
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personId: Long,
    ): List<LeaveDay>

    fun deleteByCode(code: String): Unit
}
