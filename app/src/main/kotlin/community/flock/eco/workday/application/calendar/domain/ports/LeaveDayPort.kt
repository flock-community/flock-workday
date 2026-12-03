package community.flock.eco.workday.application.calendar.domain.ports

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType

/** The leave days of the leaveday slice, as the calendar slice uses them. */
interface LeaveDayPort {
    /** The leave days of [type] with one of [statuses]. */
    fun findAllByStatusInAndType(
        statuses: Collection<ApprovalStatus>,
        type: LeaveDayType,
    ): List<LeaveDay>
}
