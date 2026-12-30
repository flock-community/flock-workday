package community.flock.eco.workday.application.job.adapters.outbound.assignment

import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import community.flock.eco.workday.application.job.domain.model.JobAssignment
import community.flock.eco.workday.application.job.domain.ports.AssignmentPort
import org.springframework.stereotype.Component

// The job slice takes the assignments from the domain service of the assignment slice
@Component
class JobAssignmentAdapter(
    private val assignmentService: AssignmentService,
) : AssignmentPort {
    override fun findByCode(code: String): JobAssignment? = assignmentService.findByCode(code)?.toJobAssignment()

    override fun findAllByInternalIds(ids: Set<Long>): List<JobAssignment> =
        assignmentService.findAllByInternalIds(ids).map { it.toJobAssignment() }
}
