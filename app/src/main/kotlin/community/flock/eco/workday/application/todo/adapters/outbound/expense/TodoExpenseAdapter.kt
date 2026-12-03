package community.flock.eco.workday.application.todo.adapters.outbound.expense

import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.expense.domain.model.CostExpense
import community.flock.eco.workday.application.expense.domain.model.Expense
import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import community.flock.eco.workday.application.expense.domain.services.ExpenseService
import community.flock.eco.workday.application.todo.domain.model.Todo
import community.flock.eco.workday.application.todo.domain.model.TodoType
import community.flock.eco.workday.application.todo.domain.ports.ExpensePort
import org.springframework.stereotype.Component

// The todo slice takes the expenses from the domain service of the expense slice
@Component
class TodoExpenseAdapter(
    private val expenseService: ExpenseService,
) : ExpensePort {
    override fun findAllByStatus(status: Status): List<Todo> = expenseService.findAllByStatus(status).map { it.toTodo() }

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
