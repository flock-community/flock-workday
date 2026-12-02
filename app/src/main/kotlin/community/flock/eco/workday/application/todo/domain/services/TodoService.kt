package community.flock.eco.workday.application.todo.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.expense.domain.model.CostExpense
import community.flock.eco.workday.application.expense.domain.model.Expense
import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import community.flock.eco.workday.application.expense.domain.services.ExpenseService
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import community.flock.eco.workday.application.todo.domain.model.Todo
import community.flock.eco.workday.application.todo.domain.model.TodoSource
import community.flock.eco.workday.application.todo.domain.model.TodoType
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.services.WorkDayService

class TodoService(
    private val leaveDayService: LeaveDayService,
    private val sickDayService: SickDayService,
    private val workDayService: WorkDayService,
    private val expenseService: ExpenseService,
) {
    /** The requested leave days, sick days, work days and expenses, of the kinds in [sources], by person and type. */
    fun findAll(sources: Set<TodoSource>): List<Todo> =
        TodoSource.entries
            .filter { it in sources }
            .flatMap { source ->
                when (source) {
                    TodoSource.LEAVE_DAY -> leaveDayService.findAllByStatus(ApprovalStatus.REQUESTED).map { it.toTodo() }
                    TodoSource.SICK_DAY -> sickDayService.findAllByStatus(ApprovalStatus.REQUESTED).map { it.toTodo() }
                    TodoSource.WORK_DAY -> workDayService.findAllByStatus(ApprovalStatus.REQUESTED).map { it.toTodo() }
                    TodoSource.EXPENSE -> expenseService.findAllByStatus(Status.REQUESTED).map { it.toTodo() }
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
