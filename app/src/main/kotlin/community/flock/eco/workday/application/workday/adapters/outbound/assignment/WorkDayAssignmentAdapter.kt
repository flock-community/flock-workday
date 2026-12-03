package community.flock.eco.workday.application.workday.adapters.outbound.assignment

import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import community.flock.eco.workday.application.workday.domain.model.WorkDayAssignment
import community.flock.eco.workday.application.workday.domain.ports.AssignmentPort
import org.springframework.stereotype.Component

// The workday slice takes the assignments from the domain service of the assignment slice
@Component
class WorkDayAssignmentAdapter(
    private val assignmentService: AssignmentService,
) : AssignmentPort {
    override fun findByCode(code: String): WorkDayAssignment? = assignmentService.findByCode(code)?.toWorkDayAssignment()
}
