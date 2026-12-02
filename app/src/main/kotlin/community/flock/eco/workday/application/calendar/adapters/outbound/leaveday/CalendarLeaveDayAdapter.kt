package community.flock.eco.workday.application.calendar.adapters.outbound.leaveday

import community.flock.eco.workday.application.calendar.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import org.springframework.stereotype.Component

// The calendar slice takes the leave days from the domain service of the leaveday slice
@Component
class CalendarLeaveDayAdapter(
    private val leaveDayService: LeaveDayService,
) : LeaveDayPort {
    override fun findAllByStatusInAndType(
        statuses: Collection<ApprovalStatus>,
        type: LeaveDayType,
    ): List<LeaveDay> = leaveDayService.findAllByStatusInAndType(statuses, type)
}
