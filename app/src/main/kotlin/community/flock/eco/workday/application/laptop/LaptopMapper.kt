package community.flock.eco.workday.application.laptop

import community.flock.eco.workday.application.person.toDomain
import community.flock.eco.workday.domain.laptop.Laptop
import community.flock.eco.workday.domain.person.Person
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Address as AddressApi
import community.flock.eco.workday.api.model.Laptop as LaptopApi
import community.flock.eco.workday.api.model.Person as PersonApi
import community.flock.eco.workday.api.model.User as UserApi
import community.flock.eco.workday.application.laptop.Laptop as LaptopEntity
import community.flock.eco.workday.application.person.Person as PersonEntity

fun LaptopEntity.toDomain(): Laptop =
    mapper {
        internalId = it.id
        // K-Mapper does not null-check a nested object it maps itself, so nullable ones are mapped by hand.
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
private fun Person.produceHolder(): PersonApi {
    val noAddress: AddressApi? = null
    val noUser: UserApi? = null
    val noPhoto: String? = null
    return mapper {
        id = it.internalId
        uuid = it.uuid.toString()
        birthdate = it.birthdate?.toString()
        joinDate = it.joinDate?.toString()
        lastActiveAt = it.lastActiveAt?.toString()
        address = noAddress
        user = noUser
        fullName = it.getFullName()
        photo = noPhoto
    }
}
