package community.flock.eco.workday.application.expense.domain.ports

import community.flock.eco.workday.application.expense.domain.model.CostExpense

interface CostExpenseMailPort {
    fun sendUpdate(costExpense: CostExpense<*>)

    fun sendNotification(costExpense: CostExpense<*>)
}
