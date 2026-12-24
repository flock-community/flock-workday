package community.flock.eco.workday.application.todo.domain.ports

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.todo.domain.model.Todo

/** The unassigned days of the unassignedday slice, as the todo slice uses them. */
interface UnassignedDayPort {
    /** The unassigned days with [status], each as a todo. */
    fun findAllByStatus(status: ApprovalStatus): List<Todo>
}
