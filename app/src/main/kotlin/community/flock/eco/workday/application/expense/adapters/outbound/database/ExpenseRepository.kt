package community.flock.eco.workday.application.expense.adapters.outbound.database

import community.flock.eco.workday.application.common.domain.model.Status
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.CostExpense
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.Expense
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.TravelExpense
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface ExpenseRepository : JpaRepository<Expense, UUID> {
    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Expense>

    fun findAllByPersonUserCode(
        personCode: String,
        pageable: Pageable,
    ): Page<Expense>

    fun findAllByStatus(status: Status): Iterable<Expense>
}

@Repository
interface TravelExpenseRepository : CrudRepository<TravelExpense, UUID>

@Repository
interface CostExpenseRepository : CrudRepository<CostExpense, UUID>
