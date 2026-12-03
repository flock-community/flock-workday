package community.flock.eco.workday.application.laptop.adapters.outbound.person

import community.flock.eco.workday.application.laptop.domain.model.LaptopPerson
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.kmapper.mapper

/** A person of the person slice as the laptop slice knows it. */
fun Person.toLaptopPerson(): LaptopPerson =
    mapper {
        userCode = it.user?.code
    }
