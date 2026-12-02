package community.flock.eco.workday.application.person.service

import community.flock.eco.workday.application.common.util.toNullable
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonRepository
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import org.springframework.stereotype.Component
import java.util.UUID
import community.flock.eco.workday.application.person.domain.model.PersonPhoto as PersonPhotoDomain

/**
 * Looks up the JPA entity of a person, for slices whose own entities reference [Person] and that
 * do not have an isolated domain yet. Slices with an isolated domain use the domain PersonService.
 */
@Component
class PersonEntityFinder(
    private val personRepository: PersonRepository,
    private val personPersistenceAdapter: PersonPersistenceAdapter,
) {
    fun findByUuid(code: UUID): Person? = personRepository.findByUuid(code).toNullable()

    fun findByUserCode(userCode: String): Person? = personRepository.findByUserCode(userCode).toNullable()

    fun findByPersonCodeIdIn(personCodes: List<UUID>): Iterable<Person> = personRepository.findByUuidIn(personCodes)

    fun findPhoto(person: Person): PersonPhotoDomain? = personPersistenceAdapter.findPhoto(person.id)
}
