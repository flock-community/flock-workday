package community.flock.eco.workday.application.unassignedhours.domain.ports

import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHoursPerson
import java.util.UUID

/** The persons of the person slice, as the unassignedhours slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): UnassignedHoursPerson?

    /** The person whose user has [userCode], if there is one. */
    fun findByUserCode(userCode: String): UnassignedHoursPerson?

    /** The persons with one of the internal [ids]. */
    fun findAllByInternalIds(ids: Set<Long>): List<UnassignedHoursPerson>
}
