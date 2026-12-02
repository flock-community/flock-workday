package community.flock.eco.workday.application.person.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonName
import community.flock.eco.workday.application.person.domain.model.PersonPhoto
import community.flock.eco.workday.application.person.domain.model.PersonPhotoUpdate
import community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonName as PersonNameProjection
import community.flock.eco.workday.application.person.adapters.outbound.database.model.PersonPhoto as PersonPhotoEntity
import community.flock.eco.workday.application.user.adapters.outbound.database.model.User as UserEntity
import org.springframework.data.domain.Pageable as SpringPageable

@Component
@Transactional
class PersonPersistenceAdapter(
    private val personRepository: PersonRepository,
    private val photoRepository: PersonPhotoRepository,
    private val entityManager: EntityManager,
) : PersonPersistencePort {
    override fun findAll(pageable: Pageable): Page<Person> =
        personRepository
            .findAll(pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByActive(
        pageable: Pageable,
        active: Boolean,
    ): Page<Person> =
        personRepository
            .findAllByActive(pageable.toEntity(), active)
            .toDomainPage { toDomain() }

    override fun findAllByActive(active: Boolean): List<Person> =
        personRepository
            .findAllByActive(SpringPageable.unpaged(), active)
            .map { it.toDomain() }
            .toList()

    override fun findAllByFullName(
        pageable: Pageable,
        search: String,
    ): Page<Person> =
        personRepository
            .findAllByFullName(pageable.toEntity(), search)
            .toDomainPage { toDomain() }

    override fun findByUuid(uuid: UUID): Person? =
        personRepository
            .findByUuid(uuid)
            .toNullable()
            ?.toDomain()

    override fun findByUserCode(userCode: String): Person? =
        personRepository
            .findByUserCode(userCode)
            .toNullable()
            ?.toDomain()

    override fun findByUuidIn(uuids: List<UUID>): List<Person> = personRepository.findByUuidIn(uuids).map { it.toDomain() }

    override fun findAllActiveNames(): List<PersonName> = personRepository.findAllActiveNames().map { it.toDomain() }

    override fun findAllActiveInternalNames(date: LocalDate): List<PersonName> =
        personRepository.findAllActiveInternalNames(date).map { it.toDomain() }

    override fun save(
        person: Person,
        photo: PersonPhotoUpdate,
    ): Person {
        val user = person.user?.let { entityManager.getReference(UserEntity::class.java, it.internalId) }
        val saved = personRepository.save(person.toEntity(user))
        when (photo) {
            PersonPhotoUpdate.Keep -> Unit
            PersonPhotoUpdate.Remove -> photoRepository.deleteById(saved.id)
            is PersonPhotoUpdate.Replace -> photoRepository.save(PersonPhotoEntity(saved.id, photo.contentType, photo.data))
        }
        return saved.toDomain()
    }

    override fun deleteByUuid(uuid: UUID) = personRepository.deleteByUuid(uuid)

    override fun findPhoto(personId: Long): PersonPhoto? =
        photoRepository
            .findById(personId)
            .toNullable()
            ?.toDomain()

    private fun PersonNameProjection.toDomain() = PersonName(internalId = id, uuid = uuid, firstname = firstname, lastname = lastname)

    override fun findPhotos(personIds: Set<Long>): List<PersonPhoto> = photoRepository.findAllByPersonIdIn(personIds).map { it.toDomain() }
}
