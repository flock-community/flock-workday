package community.flock.eco.workday.application.unassignedhours.adapters.outbound.person

import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHoursPerson
import community.flock.eco.workday.application.unassignedhours.domain.ports.PersonPort
import org.springframework.stereotype.Component
import java.util.UUID

// The unassignedhours slice takes the persons from the domain service of the person slice
@Component
class UnassignedHoursPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): UnassignedHoursPerson? = personService.findByUuid(uuid)?.toUnassignedHoursPerson()

    override fun findByUserCode(userCode: String): UnassignedHoursPerson? =
        personService.findByUserCode(userCode)?.toUnassignedHoursPerson()

    override fun findAllByInternalIds(ids: Set<Long>): List<UnassignedHoursPerson> =
        personService.findAllByInternalIds(ids).map { it.toUnassignedHoursPerson() }
}
