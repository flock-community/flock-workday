package community.flock.eco.workday.application.person.domain.ports

import community.flock.eco.workday.application.common.domain.Page
import community.flock.eco.workday.application.common.domain.Pageable
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonPhoto
import community.flock.eco.workday.application.person.domain.model.PersonPhotoUpdate
import java.util.UUID

interface PersonPersistencePort {
    fun findAll(pageable: Pageable): Page<Person>

    fun findAllByActive(
        pageable: Pageable,
        active: Boolean,
    ): Page<Person>

    fun findAllByActive(active: Boolean): List<Person>

    fun findAllByFullName(
        pageable: Pageable,
        search: String,
    ): Page<Person>

    fun findByUuid(uuid: UUID): Person?

    fun findByUserCode(userCode: String): Person?

    fun findByUuidIn(uuids: List<UUID>): List<Person>

    /** Saves [person] (a new one has internal id 0) and applies [photo] to it, as one unit of work. */
    fun save(
        person: Person,
        photo: PersonPhotoUpdate,
    ): Person

    fun deleteByUuid(uuid: UUID)

    fun findPhoto(personId: Long): PersonPhoto?

    fun findPhotos(personIds: Set<Long>): List<PersonPhoto>
}
