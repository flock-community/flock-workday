package community.flock.eco.workday.application.calendar.domain.services

import community.flock.eco.workday.application.calendar.domain.model.Calendar
import community.flock.eco.workday.application.calendar.domain.model.toCalendar
import community.flock.eco.workday.application.calendar.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus

class CalendarService(
    private val leaveDayPort: LeaveDayPort,
) {
    /** The holidays that are approved or done. */
    fun getCalendar(): Calendar =
        leaveDayPort
            .findAllHolidays(listOf(ApprovalStatus.APPROVED, ApprovalStatus.DONE))
            .toCalendar()
}
