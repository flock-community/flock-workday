package community.flock.eco.workday.application.unassignedday.adapters.outbound.person

import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayPerson
import community.flock.eco.workday.application.unassignedday.domain.ports.PersonPort
import org.springframework.stereotype.Component
import java.util.UUID

// The unassignedDay slice takes the persons from the domain service of the person slice
@Component
class UnassignedDayPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): UnassignedDayPerson? = personService.findByUuid(uuid)?.toUnassignedDayPerson()

    override fun findByUserCode(userCode: String): UnassignedDayPerson? =
        personService.findByUserCode(userCode)?.toUnassignedDayPerson()

    override fun findAllByInternalIds(ids: Set<Long>): List<UnassignedDayPerson> =
        personService.findAllByInternalIds(ids).map { it.toUnassignedDayPerson() }
}
