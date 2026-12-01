package community.flock.eco.workday.application.expense.domain

interface TravelExpenseMailPort {
    fun sendUpdate(travelExpense: TravelExpense<*>)

    fun sendNotification(travelExpense: TravelExpense<*>)
}
