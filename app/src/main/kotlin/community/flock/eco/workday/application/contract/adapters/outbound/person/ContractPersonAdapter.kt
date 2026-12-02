package community.flock.eco.workday.application.contract.adapters.outbound.person

import community.flock.eco.workday.application.contract.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.util.UUID

// The contract slice takes the persons from the domain service of the person slice
@Component
class ContractPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): Person? = personService.findByUuid(uuid)
}
