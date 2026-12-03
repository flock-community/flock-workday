package community.flock.eco.workday.application.contract.domain.ports

import community.flock.eco.workday.application.contract.domain.model.ContractPerson
import java.util.UUID

/** The persons of the person slice, as the contract slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): ContractPerson?
}
