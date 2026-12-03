package community.flock.eco.workday.application.expense.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.domain.model.Status
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import java.time.LocalDate
import java.util.UUID

@Entity
@EntityListeners(EventEntityListeners::class)
class TravelExpense(
    id: UUID = UUID.randomUUID(),
    date: LocalDate,
    description: String?,
    personId: Long,
    status: Status,
    val distance: Double,
    val allowance: Double,
) : Expense(id, date, description, personId, status, ExpenseType.TRAVEL)
