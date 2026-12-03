package community.flock.eco.workday.application.todo.adapters.outbound.expense

import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.expense.domain.model.Expense
import community.flock.eco.workday.application.expense.domain.services.ExpenseService
import community.flock.eco.workday.application.todo.domain.ports.ExpensePort
import org.springframework.stereotype.Component

// The todo slice takes the expenses from the domain service of the expense slice
@Component
class TodoExpenseAdapter(
    private val expenseService: ExpenseService,
) : ExpensePort {
    override fun findAllByStatus(status: Status): List<Expense<*>> = expenseService.findAllByStatus(status)
}
