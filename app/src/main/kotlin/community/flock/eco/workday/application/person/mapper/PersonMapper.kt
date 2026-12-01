package community.flock.eco.workday.application.person.mapper

import community.flock.eco.workday.application.person.domain.Address
import community.flock.eco.workday.application.person.domain.Person
import community.flock.eco.workday.application.person.domain.PersonEvent
import community.flock.eco.workday.application.person.domain.PersonPhoto
import community.flock.eco.workday.application.user.domain.User
import community.flock.eco.workday.application.user.mapper.toDomain
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Address as AddressApi
import community.flock.eco.workday.api.model.Person as PersonApi
import community.flock.eco.workday.api.model.PersonEvent as PersonEventApi
import community.flock.eco.workday.api.model.User as UserApi
import community.flock.eco.workday.application.person.model.Address as AddressEntity
import community.flock.eco.workday.application.person.model.Person as PersonEntity
import community.flock.eco.workday.application.person.model.PersonPhoto as PersonPhotoEntity
import community.flock.eco.workday.application.user.model.User as UserEntity

fun PersonEntity.toDomain(): Person =
    mapper {
        internalId = it.id
        // These columns lack NOT NULL, so JPA can hydrate null into the entity's non-null properties.
        firstname = orEmpty(it.firstname)
        lastname = orEmpty(it.lastname)
        email = orEmpty(it.email)
        position = orEmpty(it.position)
        address = it.address?.toDomain()
        user = it.user?.toDomain()
    }

private fun orEmpty(value: String?): String = value ?: ""

/** The entity to save for [this] person; [user] is the entity of the person's user, when there is one. */
fun Person.toEntity(user: UserEntity?): PersonEntity =
    mapper {
        id = it.internalId
        address = it.address?.toEntity()
        this.user = user
    }

fun AddressEntity.toDomain(): Address = mapper()

fun Address.toEntity(): AddressEntity = mapper()

fun PersonPhotoEntity.toDomain(): PersonPhoto = mapper()

fun Person.produce(personPhoto: PersonPhoto?): PersonApi =
    mapper {
        id = it.internalId
        uuid = it.uuid.toString()
        birthdate = it.birthdate?.toString()
        joinDate = it.joinDate?.toString()
        lastActiveAt = it.lastActiveAt?.toString()
        address = it.address?.produce()
        user = it.user?.produce()
        fullName = it.getFullName().trim().ifBlank { null }
        photo = personPhoto?.dataUrl()
    }

fun Address.produce(): AddressApi = mapper()

/** A person's user is shown without its accounts. */
private fun User.produce(): UserApi =
    mapper {
        id = it.code
        authorities = it.authorities.toList()
        accounts = null
        created = it.created?.toString()
    }

fun PersonEvent.produce(personPhoto: PersonPhoto?): PersonEventApi =
    mapper {
        person = it.person.produce(personPhoto)
        eventDate = it.eventDate.toString()
    }
