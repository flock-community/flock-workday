package community.flock.eco.workday.application.laptop.mapper

import community.flock.eco.workday.application.laptop.domain.Laptop
import community.flock.eco.workday.application.person.domain.Person
import community.flock.eco.workday.application.person.mapper.toDomain
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Laptop as LaptopApi
import community.flock.eco.workday.api.model.Person as PersonApi
import community.flock.eco.workday.application.laptop.model.Laptop as LaptopEntity
import community.flock.eco.workday.application.person.model.Person as PersonEntity

fun LaptopEntity.toDomain(): Laptop =
    mapper {
        internalId = it.id
        // K-Mapper does not see properties the entity inherits, so those are mapped by hand.
        code = it.code
        person = it.person?.toDomain()
    }

/** The entity to save for [this] laptop; [person] is the entity of the person it is handed out to. */
fun Laptop.toEntity(person: PersonEntity?): LaptopEntity =
    mapper {
        id = it.internalId
        this.person = person
    }

fun Laptop.produce(): LaptopApi =
    mapper {
        id = it.internalId
        purchaseDate = it.purchaseDate?.toString()
        person = it.person?.produceHolder()
    }

/** The person a laptop is handed out to, without address, user and photo. */
private fun Person.produceHolder(): PersonApi =
    mapper {
        id = it.internalId
        uuid = it.uuid.toString()
        birthdate = it.birthdate?.toString()
        joinDate = it.joinDate?.toString()
        lastActiveAt = it.lastActiveAt?.toString()
        address = null
        user = null
        fullName = it.getFullName()
        photo = null
    }
