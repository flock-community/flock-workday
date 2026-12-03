package community.flock.eco.workday.application.laptop.domain.ports

import community.flock.eco.workday.application.laptop.domain.model.LaptopPerson
import java.util.UUID

/** The persons of the person slice, as the laptop slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): LaptopPerson?

    /** The person whose user has [userCode], if there is one. */
    fun findByUserCode(userCode: String): LaptopPerson?

    /** The persons with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<LaptopPerson>
}
