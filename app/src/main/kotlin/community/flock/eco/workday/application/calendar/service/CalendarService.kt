package community.flock.eco.workday.application.calendar.service

import community.flock.eco.workday.application.common.domain.Status
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.service.LeaveDayEntityFinder
import org.springframework.stereotype.Service

@Service
class CalendarService(
    private val leaveDayEntityFinder: LeaveDayEntityFinder,
) {
    fun getCalendar() =
        leaveDayEntityFinder
            .findAllByStatusInAndType(listOf(Status.APPROVED, Status.DONE), LeaveDayType.HOLIDAY)
            .toCalendar()
}
