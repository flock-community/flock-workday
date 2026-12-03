package community.flock.eco.workday.application.contract.domain.ports

import community.flock.eco.workday.application.contract.domain.model.ContractPerson
import java.util.UUID

/** The persons of the person slice, as the contract slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): ContractPerson?

    /** The person whose user has [userCode], if there is one. */
    fun findByUserCode(userCode: String): ContractPerson?

    /** The persons with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<ContractPerson>
}
