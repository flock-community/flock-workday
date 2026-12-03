package community.flock.eco.workday.application.todo.domain.ports

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.sickday.domain.model.SickDay

/** The sick days of the sickday slice, as the todo slice uses them. */
interface SickDayPort {
    /** The sick days with [status]. */
    fun findAllByStatus(status: ApprovalStatus): List<SickDay>
}
