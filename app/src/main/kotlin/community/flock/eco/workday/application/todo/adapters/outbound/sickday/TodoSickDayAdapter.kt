package community.flock.eco.workday.application.todo.adapters.outbound.sickday

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import community.flock.eco.workday.application.todo.domain.model.Todo
import community.flock.eco.workday.application.todo.domain.model.TodoType
import community.flock.eco.workday.application.todo.domain.ports.SickDayPort
import org.springframework.stereotype.Component

// The todo slice takes the sick days from the domain service of the sickday slice
@Component
class TodoSickDayAdapter(
    private val sickDayService: SickDayService,
) : SickDayPort {
    override fun findAllByStatus(status: ApprovalStatus): List<Todo> = sickDayService.findAllByStatus(status).map { it.toTodo() }

    private fun SickDay.toTodo(): Todo {
        // Kept as it was: a sick day without a person, which the service never saves, fails the list
        val person = person ?: error("Sick day $code has no person")
        return Todo(
            id = code,
            type = TodoType.SICKDAY,
            personId = person.uuid,
            personName = person.getFullName(),
            description = "$from - $to",
        )
    }
}
