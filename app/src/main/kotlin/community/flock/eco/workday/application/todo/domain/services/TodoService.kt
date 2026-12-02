package community.flock.eco.workday.application.todo.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.expense.domain.model.CostExpense
import community.flock.eco.workday.application.expense.domain.model.Expense
import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import community.flock.eco.workday.application.expense.domain.ports.ExpensePersistencePort
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort
import community.flock.eco.workday.application.todo.domain.model.Todo
import community.flock.eco.workday.application.todo.domain.model.TodoSource
import community.flock.eco.workday.application.todo.domain.model.TodoType
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort

class TodoService(
    private val leaveDayRepository: LeaveDayPersistencePort,
    private val sickDayRepository: SickDayPersistencePort,
    private val workDayRepository: WorkDayPersistencePort,
    private val expenseRepository: ExpensePersistencePort,
) {
    /** The requested leave days, sick days, work days and expenses, of the kinds in [sources], by person and type. */
    fun findAll(sources: Set<TodoSource>): List<Todo> =
        TodoSource.entries
            .filter { it in sources }
            .flatMap { source ->
                when (source) {
                    TodoSource.LEAVE_DAY -> leaveDayRepository.findAllByStatus(ApprovalStatus.REQUESTED).map { it.toTodo() }
                    TodoSource.SICK_DAY -> sickDayRepository.findAllByStatus(ApprovalStatus.REQUESTED).map { it.toTodo() }
                    TodoSource.WORK_DAY -> workDayRepository.findAllByStatus(ApprovalStatus.REQUESTED).map { it.toTodo() }
                    TodoSource.EXPENSE -> expenseRepository.findAllByStatus(Status.REQUESTED).map { it.toTodo() }
                }
            }.sortedWith(compareBy({ it.personName }, { it.type }))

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

    private fun WorkDay.toTodo() =
        Todo(
            id = code,
            type = TodoType.WORKDAY,
            personId = assignment.person.uuid,
            personName = assignment.person.getFullName(),
            description = "$from - $to",
        )

    private fun Expense<*>.toTodo() =
        Todo(
            id = id.toString(),
            type = TodoType.EXPENSE,
            personId = person.uuid,
            personName = person.getFullName(),
            description = "$description : ${amount()}",
        )

    private fun Expense<*>.amount(): String =
        when (this) {
            is CostExpense -> amount.toString()
            is TravelExpense -> "$distance / $allowance"
        }
}
