package community.flock.eco.workday.application.expense.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.domain.model.Status
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Inheritance
import jakarta.persistence.InheritanceType
import java.time.LocalDate
import java.util.UUID

@Entity
@Inheritance(
    strategy = InheritanceType.JOINED,
)
@EntityListeners(EventEntityListeners::class)
abstract class Expense(
    @Id
    open val id: UUID = UUID.randomUUID(),
    open val date: LocalDate = LocalDate.now(),
    open val description: String? = null,
    // The person lives in the person slice: the expense holds its internal id only.
    @Column(name = "person_id")
    open val personId: Long,
    @Enumerated(EnumType.STRING)
    val status: Status = Status.REQUESTED,
    @Enumerated(EnumType.STRING)
    open val type: ExpenseType,
)
