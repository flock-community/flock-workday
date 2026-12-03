package community.flock.eco.workday.application.event.adapters.outbound.person

import community.flock.eco.workday.application.event.domain.model.EventPerson
import community.flock.eco.workday.application.event.domain.model.EventPersonName
import community.flock.eco.workday.application.event.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The event slice takes the persons from the domain service of the person slice
@Component
class EventPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): EventPerson? = personService.findByUuid(uuid)?.toEventPerson()

    override fun findByUserCode(userCode: String): EventPerson? = personService.findByUserCode(userCode)?.toEventPerson()

    override fun findByPersonCodeIdIn(uuids: List<UUID>): List<EventPerson> =
        personService.findByPersonCodeIdIn(uuids).map {
            it.toEventPerson()
        }

    override fun findAllActiveNames(): List<EventPersonName> = personService.findAllActiveNames().map { it.toEventPersonName() }

    override fun findAllActiveInternalNames(date: LocalDate): List<EventPersonName> =
        personService.findAllActiveInternalNames(date).map { it.toEventPersonName() }
}
