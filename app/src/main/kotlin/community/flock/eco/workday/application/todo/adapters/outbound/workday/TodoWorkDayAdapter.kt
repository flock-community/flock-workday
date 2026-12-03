package community.flock.eco.workday.application.todo.adapters.outbound.workday

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.todo.domain.model.Todo
import community.flock.eco.workday.application.todo.domain.model.TodoType
import community.flock.eco.workday.application.todo.domain.ports.WorkDayPort
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.springframework.stereotype.Component

// The todo slice takes the work days from the domain service of the workday slice
@Component
class TodoWorkDayAdapter(
    private val workDayService: WorkDayService,
) : WorkDayPort {
    override fun findAllByStatus(status: ApprovalStatus): List<Todo> = workDayService.findAllByStatus(status).map { it.toTodo() }

    private fun WorkDay.toTodo() =
        Todo(
            id = code,
            type = TodoType.WORKDAY,
            personId = assignment.person.uuid,
            personName = assignment.person.getFullName(),
            description = "$from - $to",
        )
}
