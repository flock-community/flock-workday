package community.flock.eco.workday.application.leaveday.domain.ports

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import java.time.LocalDate
import java.util.UUID

interface LeaveDayPersistencePort {
    fun findByCode(code: String): LeaveDay?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): LeaveDay?

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<LeaveDay>

    /** The leave days of the person behind the user with [userCode]. */
    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<LeaveDay>

    fun findAllByStatus(status: ApprovalStatus): List<LeaveDay>

    /** The leave days of [type] with one of [statuses]. */
    fun findAllByStatusInAndType(
        statuses: Collection<ApprovalStatus>,
        type: LeaveDayType,
    ): List<LeaveDay>

    /** The leave days that have at least one day between [from] and [to]; they may also have days outside of it. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<LeaveDay>

    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<LeaveDay>

    /** Saves [leaveDay]; a new one has internal id 0. */
    fun save(leaveDay: LeaveDay): LeaveDay

    fun deleteByCode(code: String)
}
