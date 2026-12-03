package community.flock.eco.workday.application.cv.domain.ports

import java.util.UUID

/** The logos of the logo slice, as the cv slice uses them: images to show with an assignment. */
interface LogoPort {
    /** The image of the logo with [id], if there is one. */
    fun findImage(id: UUID): ByteArray?

    /** Whether there is a logo with [id]. */
    fun exists(id: UUID): Boolean
}
