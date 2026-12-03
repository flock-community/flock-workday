package community.flock.eco.workday.application.calendar.domain.ports

import community.flock.eco.workday.application.calendar.domain.model.Holiday
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus

/** The leave days of the leaveday slice, as the calendar slice uses them: the holidays. */
interface LeaveDayPort {
    /** The holidays with one of [statuses]. */
    fun findAllHolidays(statuses: Collection<ApprovalStatus>): List<Holiday>
}
