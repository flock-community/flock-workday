package community.flock.eco.workday.application.todo.domain.ports

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.workday.domain.model.WorkDay

/** The work days of the workday slice, as the todo slice uses them. */
interface WorkDayPort {
    /** The work days with [status]. */
    fun findAllByStatus(status: ApprovalStatus): List<WorkDay>
}
