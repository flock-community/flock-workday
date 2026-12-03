package community.flock.eco.workday.application.aggregation.domain.ports

import community.flock.eco.workday.application.aggregation.domain.model.Person
import java.util.UUID

/** The persons of the person slice, as the aggregation slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): Person?

    /** The person whose user has [userCode], if there is one. */
    fun findByUserCode(userCode: String): Person?
}
