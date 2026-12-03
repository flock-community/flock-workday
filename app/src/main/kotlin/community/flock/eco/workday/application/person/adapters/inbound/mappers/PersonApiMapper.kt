package community.flock.eco.workday.application.person.adapters.inbound.mappers

import community.flock.eco.workday.application.person.domain.model.Address
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonEvent
import community.flock.eco.workday.application.person.domain.model.PersonPhoto
import community.flock.eco.workday.application.person.domain.model.PersonUser
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Address as AddressApi
import community.flock.eco.workday.api.model.Person as PersonApi
import community.flock.eco.workday.api.model.PersonEvent as PersonEventApi
import community.flock.eco.workday.api.model.User as UserApi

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
private fun PersonUser.produce(): UserApi =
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
