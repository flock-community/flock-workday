package community.flock.eco.workday.application.budget.domain.ports

import community.flock.eco.workday.application.budget.domain.model.BudgetContract
import java.time.LocalDate
import java.util.UUID

/** The contracts of the contract slice, as the budget slice uses them. */
interface ContractPort {
    /** The internal contracts of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveInternalByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<BudgetContract>
}
