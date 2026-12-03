package community.flock.eco.workday.application.person.adapters.outbound.database.mappers

import community.flock.eco.workday.application.person.domain.model.Address
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonPhoto
import community.flock.eco.workday.application.person.domain.model.PersonUser
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Address as AddressEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.PersonPhoto as PersonPhotoEntity

/** The domain person of [this] entity; [user] is the person's user, loaded by the adapter from [PersonEntity.userId]. */
fun PersonEntity.toDomain(user: PersonUser?): Person =
    mapper {
        internalId = it.id
        // These columns lack NOT NULL, so JPA can hydrate null into the entity's non-null properties.
        firstname = orEmpty(it.firstname)
        lastname = orEmpty(it.lastname)
        email = orEmpty(it.email)
        position = orEmpty(it.position)
        address = it.address?.toDomain()
        this.user = user
    }

private fun orEmpty(value: String?): String = value ?: ""

fun Person.toEntity(): PersonEntity =
    mapper {
        id = it.internalId
        address = it.address?.toEntity()
        userId = it.user?.internalId
    }

fun AddressEntity.toDomain(): Address = mapper()

fun Address.toEntity(): AddressEntity = mapper()

fun PersonPhotoEntity.toDomain(): PersonPhoto = mapper()
