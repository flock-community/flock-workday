package community.flock.eco.workday.application.leaveday.repository

import community.flock.eco.workday.application.common.domain.Status
import community.flock.eco.workday.application.leaveday.model.LeaveDay
import community.flock.eco.workday.application.leaveday.model.LeaveDayType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional
import java.util.UUID

@Repository
interface LeaveDayRepository : JpaRepository<LeaveDay, Long> {
    fun findByCode(code: String): Optional<LeaveDay>

    fun findAllByPersonUuid(personCode: UUID): Iterable<LeaveDay>

    fun findAllByPersonUuid(
        personCode: UUID,
        pageable: Pageable,
    ): Page<LeaveDay>

    fun findAllByPersonUserCode(
        personCode: String,
        pageable: Pageable,
    ): Page<LeaveDay>

    fun findAllByStatus(status: Status): Iterable<LeaveDay>

    fun findAllByStatusInAndType(
        statuses: Collection<Status>,
        type: LeaveDayType,
    ): Iterable<LeaveDay>

    fun deleteByCode(code: String): Unit
}
