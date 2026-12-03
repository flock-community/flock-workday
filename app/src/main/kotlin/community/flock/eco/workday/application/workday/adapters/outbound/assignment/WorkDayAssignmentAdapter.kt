package community.flock.eco.workday.application.workday.adapters.outbound.assignment

import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import community.flock.eco.workday.application.workday.domain.model.WorkDayAssignment
import community.flock.eco.workday.application.workday.domain.ports.AssignmentPort
import org.springframework.stereotype.Component
import java.util.UUID

// The workday slice takes the assignments from the domain service of the assignment slice
@Component
class WorkDayAssignmentAdapter(
    private val assignmentService: AssignmentService,
) : AssignmentPort {
    override fun findByCode(code: String): WorkDayAssignment? = assignmentService.findByCode(code)?.toWorkDayAssignment()

    override fun findAllByInternalIds(ids: Set<Long>): List<WorkDayAssignment> =
        assignmentService.findAllByInternalIds(ids).map { it.toWorkDayAssignment() }

    override fun findAllByPersonUuid(personUuid: UUID): List<WorkDayAssignment> =
        assignmentService.findAllByPersonUuid(personUuid).content.map { it.toWorkDayAssignment() }

    override fun findAllByPersonUserCode(userCode: String): List<WorkDayAssignment> =
        assignmentService.findAllByPersonUserCode(userCode).content.map { it.toWorkDayAssignment() }
}
