package community.flock.eco.workday.application.assignment.adapters.outbound.person

import community.flock.eco.workday.application.assignment.domain.model.AssignmentPerson
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.kmapper.mapper

/** A person of the person slice as the assignment slice knows it. */
fun Person.toAssignmentPerson(): AssignmentPerson =
    mapper {
        userCode = it.user?.code
    }
