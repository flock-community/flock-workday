package community.flock.eco.workday.application.laptop.adapters.outbound.database.mappers

import community.flock.eco.workday.application.laptop.domain.model.Laptop
import community.flock.eco.workday.application.laptop.domain.model.LaptopPerson
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.laptop.adapters.outbound.database.model.Laptop as LaptopEntity

/** The domain laptop of [this] entity; [person] is the person its person id refers to. */
fun LaptopEntity.toDomain(person: LaptopPerson?): Laptop =
    mapper {
        internalId = it.id
        this.person = person
    }

fun Laptop.toEntity(): LaptopEntity =
    mapper {
        id = it.internalId
        personId = it.person?.internalId
    }
