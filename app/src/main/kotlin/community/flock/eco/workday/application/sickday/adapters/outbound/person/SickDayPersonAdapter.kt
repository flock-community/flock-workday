package community.flock.eco.workday.application.sickday.adapters.outbound.person

import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.sickday.domain.model.SickDayPerson
import community.flock.eco.workday.application.sickday.domain.ports.PersonPort
import org.springframework.stereotype.Component
import java.util.UUID

// The sickday slice takes the persons from the domain service of the person slice
@Component
class SickDayPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): SickDayPerson? = personService.findByUuid(uuid)?.toSickDayPerson()

    override fun findByUserCode(userCode: String): SickDayPerson? = personService.findByUserCode(userCode)?.toSickDayPerson()

    override fun findAllByInternalIds(ids: Set<Long>): List<SickDayPerson> =
        personService.findAllByInternalIds(ids).map {
            it.toSickDayPerson()
        }
}
