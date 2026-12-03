package community.flock.eco.workday.application.todo.adapters.outbound.leaveday

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.todo.domain.model.Todo
import community.flock.eco.workday.application.todo.domain.model.TodoType
import community.flock.eco.workday.application.todo.domain.ports.LeaveDayPort
import org.springframework.stereotype.Component

// The todo slice takes the leave days from the domain service of the leaveday slice
@Component
class TodoLeaveDayAdapter(
    private val leaveDayService: LeaveDayService,
) : LeaveDayPort {
    override fun findAllByStatus(status: ApprovalStatus): List<Todo> = leaveDayService.findAllByStatus(status).map { it.toTodo() }

    private fun LeaveDay.toTodo() =
        Todo(
            id = code,
            type = type.toTodoType(),
            personId = person.uuid,
            personName = person.getFullName(),
            description = "$from - $to",
        )

    private fun LeaveDayType.toTodoType() =
        when (this) {
            LeaveDayType.HOLIDAY -> TodoType.HOLIDAY
            LeaveDayType.PLUSDAY -> TodoType.PLUSDAY
            LeaveDayType.PAID_PARENTAL_LEAVE -> TodoType.PAID_PARENTAL_LEAVE
            LeaveDayType.UNPAID_PARENTAL_LEAVE -> TodoType.UNPAID_PARENTAL_LEAVE
            LeaveDayType.PAID_LEAVE -> TodoType.PAID_LEAVE
        }
}
