package community.flock.eco.workday.application.leaveday.adapters.outbound.person

import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayPerson
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.kmapper.mapper

/** A person of the person slice as the leaveday slice knows it. */
fun Person.toLeaveDayPerson(): LeaveDayPerson =
    mapper {
        userCode = it.user?.code
    }
