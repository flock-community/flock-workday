package community.flock.eco.workday.application.cv.adapters.outbound.person

import community.flock.eco.workday.application.cv.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonPhoto
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.util.UUID

// The cv slice takes the persons from the domain service of the person slice
@Component
class CvPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): Person? = personService.findByUuid(uuid)

    override fun findPhoto(person: Person): PersonPhoto? = personService.findPhoto(person)
}
