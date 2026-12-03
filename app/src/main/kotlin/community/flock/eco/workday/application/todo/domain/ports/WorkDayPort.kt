package community.flock.eco.workday.application.todo.domain.ports

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.todo.domain.model.Todo

/** The work days of the workday slice, as the todo slice uses them. */
interface WorkDayPort {
    /** The work days with [status], each as a todo. */
    fun findAllByStatus(status: ApprovalStatus): List<Todo>
}
