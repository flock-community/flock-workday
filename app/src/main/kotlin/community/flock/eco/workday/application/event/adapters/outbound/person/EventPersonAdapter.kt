package community.flock.eco.workday.application.event.adapters.outbound.person

import community.flock.eco.workday.application.event.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonName
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The event slice takes the persons from the domain service of the person slice
@Component
class EventPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): Person? = personService.findByUuid(uuid)

    override fun findByPersonCodeIdIn(uuids: List<UUID>): List<Person> = personService.findByPersonCodeIdIn(uuids)

    override fun findAllActiveNames(): List<PersonName> = personService.findAllActiveNames()

    override fun findAllActiveInternalNames(date: LocalDate): List<PersonName> = personService.findAllActiveInternalNames(date)
}
