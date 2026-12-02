package community.flock.eco.workday.application.calendar.domain.services

import community.flock.eco.workday.application.calendar.domain.model.Calendar
import community.flock.eco.workday.application.calendar.domain.model.toCalendar
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService

class CalendarService(
    private val leaveDayService: LeaveDayService,
) {
    /** The holidays that are approved or done. */
    fun getCalendar(): Calendar =
        leaveDayService
            .findAllByStatusInAndType(listOf(ApprovalStatus.APPROVED, ApprovalStatus.DONE), LeaveDayType.HOLIDAY)
            .toCalendar()
}
