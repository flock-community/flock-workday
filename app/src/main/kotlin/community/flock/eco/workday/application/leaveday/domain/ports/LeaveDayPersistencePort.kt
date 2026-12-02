package community.flock.eco.workday.application.leaveday.domain.ports

import community.flock.eco.workday.application.common.domain.Page
import community.flock.eco.workday.application.common.domain.Pageable
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import java.util.UUID

interface LeaveDayPersistencePort {
    fun findByCode(code: String): LeaveDay?

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<LeaveDay>

    /** The leave days of the person behind the user with [userCode]. */
    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<LeaveDay>

    /** Saves [leaveDay]; a new one has internal id 0. */
    fun save(leaveDay: LeaveDay): LeaveDay

    fun deleteByCode(code: String)
}
