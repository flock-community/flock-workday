package community.flock.eco.workday.application.calendar.adapters.outbound.leaveday

import community.flock.eco.workday.application.calendar.domain.model.Holiday
import community.flock.eco.workday.application.calendar.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import org.springframework.stereotype.Component

// The calendar slice takes the holidays from the domain service of the leaveday slice
@Component
class CalendarLeaveDayAdapter(
    private val leaveDayService: LeaveDayService,
) : LeaveDayPort {
    override fun findAllHolidays(statuses: Collection<ApprovalStatus>): List<Holiday> =
        leaveDayService
            .findAllByStatusInAndType(statuses, LeaveDayType.HOLIDAY)
            .map { Holiday(code = it.code, from = it.from, to = it.to, personName = it.person.getFullName()) }
}
