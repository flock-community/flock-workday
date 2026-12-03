package community.flock.eco.workday.application.event.domain.ports

import community.flock.eco.workday.application.event.domain.model.HackTimeContract
import java.time.LocalDate
import java.util.UUID

/** The contracts of the contract slice, as the event slice uses them. */
interface ContractPort {
    /** The internal contracts that have at least one day between [from] and [to]. */
    fun findAllActiveInternal(
        from: LocalDate,
        to: LocalDate,
    ): List<HackTimeContract>

    /** The internal contracts of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveInternalByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<HackTimeContract>
}
