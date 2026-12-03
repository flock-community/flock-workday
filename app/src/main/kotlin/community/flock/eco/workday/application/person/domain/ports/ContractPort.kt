package community.flock.eco.workday.application.person.domain.ports

import community.flock.eco.workday.application.contract.domain.model.Contract
import java.time.LocalDate
import java.util.UUID

/** The contracts of the contract slice, as the person slice uses them. */
interface ContractPort {
    /** The contracts that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<Contract>

    /** The contracts of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Contract>
}
