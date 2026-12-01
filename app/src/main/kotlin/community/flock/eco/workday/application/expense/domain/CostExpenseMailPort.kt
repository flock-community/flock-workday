package community.flock.eco.workday.application.expense.domain

interface CostExpenseMailPort {
    fun sendUpdate(costExpense: CostExpense<*>)

    fun sendNotification(costExpense: CostExpense<*>)
}
