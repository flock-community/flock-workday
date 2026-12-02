package community.flock.eco.workday.application.expense.domain.ports

import community.flock.eco.workday.application.expense.domain.model.TravelExpense

interface TravelExpenseMailPort {
    fun sendUpdate(travelExpense: TravelExpense<*>)

    fun sendNotification(travelExpense: TravelExpense<*>)
}
