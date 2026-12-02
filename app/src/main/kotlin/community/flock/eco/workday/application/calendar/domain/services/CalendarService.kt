package community.flock.eco.workday.application.calendar.domain.services

import community.flock.eco.workday.application.calendar.domain.model.Calendar
import community.flock.eco.workday.application.calendar.domain.model.toCalendar
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort

class CalendarService(
    private val leaveDayRepository: LeaveDayPersistencePort,
) {
    /** The holidays that are approved or done. */
    fun getCalendar(): Calendar =
        leaveDayRepository
            .findAllByStatusInAndType(listOf(ApprovalStatus.APPROVED, ApprovalStatus.DONE), LeaveDayType.HOLIDAY)
            .toCalendar()
}
