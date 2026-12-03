package community.flock.eco.workday.application.cv.adapters.outbound.person

import community.flock.eco.workday.application.cv.domain.model.CvPerson
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.kmapper.mapper

/** A person of the person slice as the cv slice knows it. */
fun Person.toCvPerson(): CvPerson =
    mapper {
        userCode = it.user?.code
    }
