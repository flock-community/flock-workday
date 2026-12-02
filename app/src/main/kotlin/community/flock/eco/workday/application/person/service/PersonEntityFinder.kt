package community.flock.eco.workday.application.person.service

import community.flock.eco.workday.application.common.util.toNullable
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonRepository
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * Looks up the JPA entity of a person, for slices whose own entities reference [Person] and that
 * do not have an isolated domain yet. Slices with an isolated domain use the domain PersonService.
 */
@Component
class PersonEntityFinder(
    private val personRepository: PersonRepository,
) {
    fun findByUuid(code: UUID): Person? = personRepository.findByUuid(code).toNullable()

    fun findByUserCode(userCode: String): Person? = personRepository.findByUserCode(userCode).toNullable()
}
