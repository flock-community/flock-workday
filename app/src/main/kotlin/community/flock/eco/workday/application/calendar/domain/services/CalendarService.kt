package community.flock.eco.workday.application.calendar.domain.services

import community.flock.eco.workday.application.calendar.domain.model.Calendar
import community.flock.eco.workday.application.calendar.domain.model.toCalendar
import community.flock.eco.workday.application.calendar.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType

class CalendarService(
    private val leaveDayPort: LeaveDayPort,
) {
    /** The holidays that are approved or done. */
    fun getCalendar(): Calendar =
        leaveDayPort
            .findAllByStatusInAndType(listOf(ApprovalStatus.APPROVED, ApprovalStatus.DONE), LeaveDayType.HOLIDAY)
            .toCalendar()
}
