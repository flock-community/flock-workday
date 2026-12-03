package community.flock.eco.workday.application.laptop.adapters.inbound.mappers

import community.flock.eco.workday.application.laptop.domain.model.Laptop
import community.flock.eco.workday.application.laptop.domain.model.LaptopPerson
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Laptop as LaptopApi
import community.flock.eco.workday.api.model.Person as PersonApi

fun Laptop.produce(): LaptopApi =
    mapper {
        id = it.internalId
        purchaseDate = it.purchaseDate?.toString()
        person = it.person?.produceHolder()
    }

/** The person a laptop is handed out to, without address, user and photo. */
private fun LaptopPerson.produceHolder(): PersonApi =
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
