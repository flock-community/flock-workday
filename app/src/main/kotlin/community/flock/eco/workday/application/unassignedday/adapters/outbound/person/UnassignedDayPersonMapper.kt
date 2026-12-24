package community.flock.eco.workday.application.unassignedday.adapters.outbound.person

import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayPerson
import community.flock.kmapper.mapper

/** A person of the person slice as the unassignedday slice knows it. */
fun Person.toUnassignedDayPerson(): UnassignedDayPerson =
    mapper {
        userCode = it.user?.code
    }
