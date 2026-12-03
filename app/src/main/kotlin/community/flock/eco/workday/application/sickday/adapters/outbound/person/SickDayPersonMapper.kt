package community.flock.eco.workday.application.sickday.adapters.outbound.person

import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.sickday.domain.model.SickDayPerson
import community.flock.kmapper.mapper

/** A person of the person slice as the sickday slice knows it. */
fun Person.toSickDayPerson(): SickDayPerson =
    mapper {
        userCode = it.user?.code
    }
