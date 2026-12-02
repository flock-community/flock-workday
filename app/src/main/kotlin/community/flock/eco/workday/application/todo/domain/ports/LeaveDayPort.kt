package community.flock.eco.workday.application.todo.domain.ports

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay

/** The leave days of the leaveday slice, as the todo slice uses them. */
interface LeaveDayPort {
    /** The leave days with [status]. */
    fun findAllByStatus(status: ApprovalStatus): List<LeaveDay>
}
