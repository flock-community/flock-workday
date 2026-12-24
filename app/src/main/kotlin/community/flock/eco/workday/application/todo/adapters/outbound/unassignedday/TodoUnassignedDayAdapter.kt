package community.flock.eco.workday.application.todo.adapters.outbound.unassignedday

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.todo.domain.model.Todo
import community.flock.eco.workday.application.todo.domain.model.TodoType
import community.flock.eco.workday.application.todo.domain.ports.UnassignedDayPort
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay
import community.flock.eco.workday.application.unassignedday.domain.services.UnassignedDayService
import org.springframework.stereotype.Component

// The todo slice takes the unassigned days from the domain service of the unassignedday slice
@Component
class TodoUnassignedDayAdapter(
    private val unassignedDayService: UnassignedDayService,
) : UnassignedDayPort {
    override fun findAllByStatus(status: ApprovalStatus): List<Todo> = unassignedDayService.findAllByStatus(status).map { it.toTodo() }

    private fun UnassignedDay.toTodo() =
        Todo(
            id = code,
            type = TodoType.UNASSIGNED_DAY,
            personId = person.uuid,
            personName = person.getFullName(),
            description = "$from - $to",
        )
}
