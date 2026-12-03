package community.flock.eco.workday.application.person.adapters.outbound.database.mappers

import community.flock.eco.workday.application.person.adapters.outbound.user.toPersonUser
import community.flock.eco.workday.application.person.domain.model.Address
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonPhoto
import community.flock.eco.workday.application.user.adapters.outbound.database.mappers.toDomain
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Address as AddressEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.PersonPhoto as PersonPhotoEntity
import community.flock.eco.workday.application.user.adapters.outbound.database.model.User as UserEntity

fun PersonEntity.toDomain(): Person =
    mapper {
        internalId = it.id
        // These columns lack NOT NULL, so JPA can hydrate null into the entity's non-null properties.
        firstname = orEmpty(it.firstname)
        lastname = orEmpty(it.lastname)
        email = orEmpty(it.email)
        position = orEmpty(it.position)
        address = it.address?.toDomain()
        user = it.user?.toDomain()?.toPersonUser()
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
