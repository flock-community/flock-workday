package community.flock.eco.workday.application.expense.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.domain.model.Status
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.FetchType
import java.time.LocalDate
import java.util.UUID

@Entity
@EntityListeners(EventEntityListeners::class)
class CostExpense(
    id: UUID = UUID.randomUUID(),
    date: LocalDate,
    description: String?,
    personId: Long,
    status: Status,
    val amount: Double,
    @ElementCollection(fetch = FetchType.EAGER)
    val files: MutableList<CostExpenseFile> = mutableListOf(),
) : Expense(id, date, description, personId, status, ExpenseType.COST)
