package community.flock.eco.workday.application.person.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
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
import community.flock.eco.workday.application.person.domain.ports.UserPort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonName as PersonNameProjection
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.PersonPhoto as PersonPhotoEntity
import org.springframework.data.domain.Pageable as SpringPageable

// A person refers to its user by id only: the users come from the user slice, through the user port.
@Component
@Transactional
class PersonPersistenceAdapter(
    private val personRepository: PersonRepository,
    private val photoRepository: PersonPhotoRepository,
    private val userPort: UserPort,
    private val entityManager: EntityManager,
) : PersonPersistencePort {
    override fun findAll(pageable: Pageable): Page<Person> =
        personRepository
            .findAll(pageable.toEntity())
            .toDomainPageOf { it.withUsers() }

    override fun findAllByActive(
        pageable: Pageable,
        active: Boolean,
    ): Page<Person> =
        personRepository
            .findAllByActive(pageable.toEntity(), active)
            .toDomainPageOf { it.withUsers() }

    override fun findAllByActive(active: Boolean): List<Person> =
        personRepository
            .findAllByActive(SpringPageable.unpaged(), active)
            .content
            .withUsers()

    override fun findAllByFullName(
        pageable: Pageable,
        search: String,
    ): Page<Person> =
        personRepository
            .findAllByFullName(pageable.toEntity(), search)
            .toDomainPageOf { it.withUsers() }

    override fun findByUuid(uuid: UUID): Person? =
        personRepository
            .findByUuid(uuid)
            .toNullable()
            ?.withUser()

    override fun findByUuidForUpdate(uuid: UUID): Person? =
        personRepository
            .findByUuid(uuid)
            .toNullable()
            ?.let(entityManager::locked)
            ?.withUser()

    override fun findByUserCode(userCode: String): Person? {
        val user = userPort.findByCode(userCode) ?: return null
        return personRepository
            .findByUserId(user.internalId)
            .toNullable()
            ?.toDomain(user)
    }

    override fun findByUuidIn(uuids: List<UUID>): List<Person> = personRepository.findByUuidIn(uuids).toList().withUsers()

    override fun findAllByInternalIds(ids: Set<Long>): List<Person> =
        if (ids.isEmpty()) emptyList() else personRepository.findAllById(ids).withUsers()

    override fun findAllActiveNames(): List<PersonName> = personRepository.findAllActiveNames().map { it.toDomain() }

    override fun save(
        person: Person,
        photo: PersonPhotoUpdate,
    ): Person {
        val saved = personRepository.save(person.toEntity())
        when (photo) {
            PersonPhotoUpdate.Keep -> Unit
            PersonPhotoUpdate.Remove -> photoRepository.deleteById(saved.id)
            is PersonPhotoUpdate.Replace -> photoRepository.save(PersonPhotoEntity(saved.id, photo.contentType, photo.data))
        }
        return saved.toDomain(person.user)
    }

    override fun deleteByUuid(uuid: UUID) = personRepository.deleteByUuid(uuid)

    override fun findPhoto(personId: Long): PersonPhoto? =
        photoRepository
            .findById(personId)
            .toNullable()
            ?.toDomain()

    private fun PersonNameProjection.toDomain() = PersonName(internalId = id, uuid = uuid, firstname = firstname, lastname = lastname)

    override fun findPhotos(personIds: Set<Long>): List<PersonPhoto> = photoRepository.findAllByPersonIdIn(personIds).map { it.toDomain() }

    private fun PersonEntity.withUser(): Person = listOf(this).withUsers().single()

    /** The domain persons of [this] entities, with their users loaded in one go. */
    private fun List<PersonEntity>.withUsers(): List<Person> {
        val users = userPort.findAllByInternalIds(mapNotNull { it.userId }.toSet()).associateBy { it.internalId }
        return map { it.toDomain(it.userId?.let(users::get)) }
    }
}
