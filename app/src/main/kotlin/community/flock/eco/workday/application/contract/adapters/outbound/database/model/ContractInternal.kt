package community.flock.eco.workday.application.contract.adapters.outbound.database.model

import community.flock.eco.workday.application.common.event.EventEntityListeners
import community.flock.eco.workday.application.common.model.Monthly
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@Entity
@EntityListeners(EventEntityListeners::class)
class ContractInternal(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    person: Person,
    from: LocalDate,
    to: LocalDate? = null,
    override val monthlySalary: Double,
    override val hoursPerWeek: Int,
    val holidayHours: Int,
    val hackTimeBudget: Int,
    val billable: Boolean = true,
    val trainingTimeBudget: Int = 0,
    @Column(name = "training_money_budget")
    val trainingMoneyBudget: BigDecimal = BigDecimal.ZERO,
) : Contract(id, code, from, to, person, ContractType.INTERNAL),
    Monthly {
    init {
        require(person != null) {
            "Internal contracts must have a person"
        }
    }
}
