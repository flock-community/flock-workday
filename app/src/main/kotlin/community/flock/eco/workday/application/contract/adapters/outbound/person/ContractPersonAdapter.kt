package community.flock.eco.workday.application.contract.adapters.outbound.person

import community.flock.eco.workday.application.contract.domain.model.ContractPerson
import community.flock.eco.workday.application.contract.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.util.UUID

// The contract slice takes the persons from the domain service of the person slice
@Component
class ContractPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): ContractPerson? = personService.findByUuid(uuid)?.toContractPerson()

    override fun findByUserCode(userCode: String): ContractPerson? = personService.findByUserCode(userCode)?.toContractPerson()

    override fun findAllByInternalIds(ids: Set<Long>): List<ContractPerson> =
        personService.findAllByInternalIds(ids).map {
            it.toContractPerson()
        }
}
