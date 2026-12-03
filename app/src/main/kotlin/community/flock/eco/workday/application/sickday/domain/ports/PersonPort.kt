package community.flock.eco.workday.application.sickday.domain.ports

import community.flock.eco.workday.application.sickday.domain.model.SickDayPerson
import java.util.UUID

/** The persons of the person slice, as the sickday slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): SickDayPerson?

    /** The person whose user has [userCode], if there is one. */
    fun findByUserCode(userCode: String): SickDayPerson?

    /** The persons with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<SickDayPerson>
}
