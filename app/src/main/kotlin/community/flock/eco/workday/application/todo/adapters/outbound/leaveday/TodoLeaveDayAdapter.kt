package community.flock.eco.workday.application.todo.adapters.outbound.leaveday

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.todo.domain.ports.LeaveDayPort
import org.springframework.stereotype.Component

// The todo slice takes the leave days from the domain service of the leaveday slice
@Component
class TodoLeaveDayAdapter(
    private val leaveDayService: LeaveDayService,
) : LeaveDayPort {
    override fun findAllByStatus(status: ApprovalStatus): List<LeaveDay> = leaveDayService.findAllByStatus(status)
}
