package community.flock.eco.workday.application.expense.domain.model

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.Document
import community.flock.eco.workday.application.person.domain.model.Person
import java.time.LocalDate
import java.util.UUID

data class CostExpense<T : ApprovalStatus>(
    override val id: UUID,
    override val date: LocalDate,
    override val description: String?,
    override val person: Person,
    override val status: T,
    val amount: Double,
    val files: List<Document>,
) : Expense<T>
