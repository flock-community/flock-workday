package community.flock.eco.workday.application.cv.adapters.outbound.person

import community.flock.eco.workday.application.cv.domain.model.CvPerson
import community.flock.eco.workday.application.cv.domain.ports.PersonPort
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.stereotype.Component
import java.util.UUID

// The cv slice takes the persons from the domain service of the person slice
@Component
class CvPersonAdapter(
    private val personService: PersonService,
) : PersonPort {
    override fun findByUuid(uuid: UUID): CvPerson? = personService.findByUuid(uuid)?.toCvPerson()

    override fun findPhoto(person: CvPerson): ByteArray? = personService.findPhotoById(person.internalId)?.data

    override fun findByUserCode(userCode: String): CvPerson? = personService.findByUserCode(userCode)?.toCvPerson()

    override fun findAllByInternalIds(ids: Set<Long>): List<CvPerson> = personService.findAllByInternalIds(ids).map { it.toCvPerson() }
}
