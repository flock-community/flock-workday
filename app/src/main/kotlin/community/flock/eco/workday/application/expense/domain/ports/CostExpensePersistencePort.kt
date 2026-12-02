package community.flock.eco.workday.application.expense.domain.ports

import community.flock.eco.workday.application.expense.domain.model.CostExpense
import java.util.UUID

interface CostExpensePersistencePort {
    fun create(costExpense: CostExpense<*>): CostExpense<*>

    fun findById(id: UUID): CostExpense<*>?

    fun updateIfExists(
        id: UUID,
        costExpense: CostExpense<*>,
    ): CostExpense<*>?
}
