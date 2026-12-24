package community.flock.eco.workday.application.unassignedhours.adapters.outbound.person

import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHoursPerson
import community.flock.kmapper.mapper

/** A person of the person slice as the unassignedhours slice knows it. */
fun Person.toUnassignedHoursPerson(): UnassignedHoursPerson =
    mapper {
        userCode = it.user?.code
    }
