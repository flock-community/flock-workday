package community.flock.eco.workday.application.expense.domain.ports

import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import java.util.UUID

interface TravelExpensePersistencePort {
    fun create(travelExpense: TravelExpense<*>): TravelExpense<*>

    fun findById(id: UUID): TravelExpense<*>?

    fun updateIfExists(
        id: UUID,
        travelExpense: TravelExpense<*>,
    ): TravelExpense<*>?
}
