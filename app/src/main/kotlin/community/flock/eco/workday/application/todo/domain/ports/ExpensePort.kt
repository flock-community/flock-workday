package community.flock.eco.workday.application.todo.domain.ports

import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.todo.domain.model.Todo

/** The expenses of the expense slice, as the todo slice uses them. */
interface ExpensePort {
    /** The expenses with [status], each as a todo. */
    fun findAllByStatus(status: Status): List<Todo>
}
