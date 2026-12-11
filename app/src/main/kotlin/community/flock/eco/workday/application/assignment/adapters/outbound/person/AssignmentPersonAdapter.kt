package community.flock.eco.workday.application.assignment.adapters.outbound.person

import community.flock.eco.workday.application.assignment.domain.model.AssignmentPerson
import community.flock.eco.workday.application.assignment.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.util.UUID

// The assignment slice takes the persons from the domain service of the person slice
@Component
class AssignmentPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): AssignmentPerson? = personService.findByUuid(uuid)?.toAssignmentPerson()

    override fun findByUserCode(userCode: String): AssignmentPerson? = personService.findByUserCode(userCode)?.toAssignmentPerson()

    override fun findAllByInternalIds(ids: Set<Long>): List<AssignmentPerson> =
        personService.findAllByInternalIds(ids).map { it.toAssignmentPerson() }
}
