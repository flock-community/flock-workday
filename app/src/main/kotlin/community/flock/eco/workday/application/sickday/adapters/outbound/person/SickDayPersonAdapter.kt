package community.flock.eco.workday.application.sickday.adapters.outbound.person

import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.sickday.domain.ports.PersonPort
import org.springframework.stereotype.Component
import java.util.UUID

// The sickday slice takes the persons from the domain service of the person slice
@Component
class SickDayPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): Person? = personService.findByUuid(uuid)
}
