package community.flock.eco.workday.application.cv.domain.ports

import community.flock.eco.workday.application.logo.domain.model.Logo
import java.util.UUID

/** The logos of the logo slice, as the cv slice uses them. */
interface LogoPort {
    /** The logo with [id], if there is one. */
    fun findById(id: UUID): Logo?

    /** Whether there is a logo with [id]. */
    fun exists(id: UUID): Boolean
}
