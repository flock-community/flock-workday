package community.flock.eco.workday.application.laptop.adapters.outbound.database.mappers

import community.flock.eco.workday.application.laptop.adapters.outbound.person.toLaptopPerson
import community.flock.eco.workday.application.laptop.domain.model.Laptop
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.laptop.adapters.outbound.database.model.Laptop as LaptopEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity

fun LaptopEntity.toDomain(): Laptop =
    mapper {
        internalId = it.id
        person = it.person?.toDomain()?.toLaptopPerson()
    }

/** The entity to save for [this] laptop; [person] is the entity of the person it is handed out to. */
fun Laptop.toEntity(person: PersonEntity?): LaptopEntity =
    mapper {
        id = it.internalId
        this.person = person
    }
