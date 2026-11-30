package community.flock.eco.workday.application.person

import community.flock.eco.workday.application.user.toDomain
import community.flock.eco.workday.domain.person.Address
import community.flock.eco.workday.domain.person.Person
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.person.Address as AddressEntity
import community.flock.eco.workday.application.person.Person as PersonEntity

fun PersonEntity.toDomain(): Person =
    mapper {
        internalId = it.id
        // K-Mapper does not null-check a nested object it maps itself, so nullable ones are mapped by hand.
        address = it.address?.toDomain()
        user = it.user?.toDomain()
    }

fun AddressEntity.toDomain(): Address = mapper()

fun Address.toEntity(): AddressEntity = mapper()
