package community.flock.eco.workday.application.expense.domain.model

import community.flock.eco.workday.application.common.domain.model.Approvable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.person.domain.model.Person
import java.time.LocalDate
import java.util.UUID

sealed interface Expense<T : ApprovalStatus> : Approvable<T> {
    val id: UUID
    val date: LocalDate
    val description: String?
    val person: Person
}
