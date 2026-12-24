package community.flock.eco.workday.application.todo.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.todo.domain.model.Todo
import community.flock.eco.workday.application.todo.domain.model.TodoSource
import community.flock.eco.workday.application.todo.domain.ports.ExpensePort
import community.flock.eco.workday.application.todo.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.todo.domain.ports.SickDayPort
import community.flock.eco.workday.application.todo.domain.ports.UnassignedDayPort
import community.flock.eco.workday.application.todo.domain.ports.WorkDayPort

class TodoService(
    private val leaveDayPort: LeaveDayPort,
    private val sickDayPort: SickDayPort,
    private val workDayPort: WorkDayPort,
    private val expensePort: ExpensePort,
    private val unassignedDayPort: UnassignedDayPort,
) {
    /** The requested leave days, sick days, work days, expenses and unassigned days, of the kinds in [sources], by person and type. */
    fun findAll(sources: Set<TodoSource>): List<Todo> =
        TodoSource.entries
            .filter { it in sources }
            .flatMap { source ->
                when (source) {
                    TodoSource.LEAVE_DAY -> leaveDayPort.findAllByStatus(ApprovalStatus.REQUESTED)
                    TodoSource.SICK_DAY -> sickDayPort.findAllByStatus(ApprovalStatus.REQUESTED)
                    TodoSource.WORK_DAY -> workDayPort.findAllByStatus(ApprovalStatus.REQUESTED)
                    TodoSource.EXPENSE -> expensePort.findAllByStatus(Status.REQUESTED)
                    TodoSource.UNASSIGNED_DAY -> unassignedDayPort.findAllByStatus(ApprovalStatus.REQUESTED)
                }
            }.sortedWith(compareBy({ it.personName }, { it.type }))
}
