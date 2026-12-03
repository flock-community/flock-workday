package community.flock.eco.workday.application.leaveday.adapters.outbound.person

import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayPerson
import community.flock.eco.workday.application.leaveday.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.util.UUID

// The leaveday slice takes the persons from the domain service of the person slice
@Component
class LeaveDayPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): LeaveDayPerson? = personService.findByUuid(uuid)?.toLeaveDayPerson()

    override fun findByUserCode(userCode: String): LeaveDayPerson? = personService.findByUserCode(userCode)?.toLeaveDayPerson()

    override fun findAllByInternalIds(ids: Set<Long>): List<LeaveDayPerson> =
        personService.findAllByInternalIds(ids).map {
            it.toLeaveDayPerson()
        }
}
