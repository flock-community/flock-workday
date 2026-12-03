package community.flock.eco.workday.application.aggregation.adapters.outbound.person

import community.flock.eco.workday.application.aggregation.domain.model.Person
import community.flock.eco.workday.application.aggregation.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.util.UUID
import community.flock.eco.workday.application.person.domain.model.Person as PersonModel

// The aggregation slice takes the persons from the domain service of the person slice
@Component
class AggregationPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): Person? = personService.findByUuid(uuid)?.toSource()

    override fun findByUserCode(userCode: String): Person? = personService.findByUserCode(userCode)?.toSource()

    private fun PersonModel.toSource() = Person(internalId, uuid, firstname, lastname, active)
}
