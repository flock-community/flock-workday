package community.flock.eco.workday.application.calendar.service

import community.flock.eco.workday.application.common.domain.Status
import community.flock.eco.workday.application.leaveday.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.repository.LeaveDayRepository
import org.springframework.stereotype.Service

@Service
class CalendarService(
    private val leaveDayRepository: LeaveDayRepository,
) {
    fun getCalendar() =
        leaveDayRepository
            .findAllByStatusInAndType(listOf(Status.APPROVED, Status.DONE), LeaveDayType.HOLIDAY)
            .toCalendar()
}
