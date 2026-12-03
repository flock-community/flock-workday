package community.flock.eco.workday.application.laptop.adapters.outbound.person

import community.flock.eco.workday.application.laptop.domain.model.LaptopPerson
import community.flock.eco.workday.application.laptop.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.util.UUID

// The laptop slice takes the persons from the domain service of the person slice
@Component
class LaptopPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): LaptopPerson? = personService.findByUuid(uuid)?.toLaptopPerson()

    override fun findByUserCode(userCode: String): LaptopPerson? = personService.findByUserCode(userCode)?.toLaptopPerson()

    override fun findAllByInternalIds(ids: Set<Long>): List<LaptopPerson> =
        personService.findAllByInternalIds(ids).map { it.toLaptopPerson() }
}
