package community.flock.eco.workday.application.cv.domain.ports

import community.flock.eco.workday.application.cv.domain.model.CvPerson
import java.util.UUID

/** The persons of the person slice, as the cv slice uses them. */
interface PersonPort {
    /** The person with [uuid], if there is one. */
    fun findByUuid(uuid: UUID): CvPerson?

    /** The photo of [person] as it is stored, if it has one. */
    fun findPhoto(person: CvPerson): ByteArray?
}
