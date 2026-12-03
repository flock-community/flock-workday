package community.flock.eco.workday.application.laptop.domain.ports

import community.flock.eco.workday.application.laptop.domain.model.LaptopPerson
import java.util.UUID

/** The persons of the person slice, as the laptop slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): LaptopPerson?
}
