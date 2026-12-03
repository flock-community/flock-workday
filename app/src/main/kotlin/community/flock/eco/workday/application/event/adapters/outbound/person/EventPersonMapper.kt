package community.flock.eco.workday.application.event.adapters.outbound.person

import community.flock.eco.workday.application.event.domain.model.EventPerson
import community.flock.eco.workday.application.event.domain.model.EventPersonName
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonName
import community.flock.kmapper.mapper

/** A person of the person slice as the event slice knows it. */
fun Person.toEventPerson(): EventPerson =
    mapper {
        userCode = it.user?.code
    }

/** The name of a person of the person slice as the event slice knows it. */
fun PersonName.toEventPersonName(): EventPersonName = mapper()
