package community.flock.eco.workday.application.expense.domain.model

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Event

sealed interface ExpenseEvent<T : ApprovalStatus> : Event {
    val entity: Expense<T>
}

data class CreateExpenseEvent<T : ApprovalStatus>(
    override val entity: Expense<T>,
) : ExpenseEvent<T>

data class UpdateExpenseEvent<T : ApprovalStatus>(
    override val entity: Expense<T>,
) : ExpenseEvent<T>

data class DeleteExpenseEvent<T : ApprovalStatus>(
    override val entity: Expense<T>,
) : ExpenseEvent<T>
