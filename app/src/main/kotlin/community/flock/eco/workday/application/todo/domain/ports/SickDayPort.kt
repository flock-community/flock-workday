package community.flock.eco.workday.application.todo.domain.ports

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.todo.domain.model.Todo

/** The sick days of the sickday slice, as the todo slice uses them. */
interface SickDayPort {
    /** The sick days with [status], each as a todo. */
    fun findAllByStatus(status: ApprovalStatus): List<Todo>
}
