package community.flock.eco.workday.application.assignment.adapters.outbound.job

import community.flock.eco.workday.application.assignment.domain.model.AssignmentJob
import community.flock.eco.workday.application.assignment.domain.ports.JobPort
import community.flock.eco.workday.application.job.domain.services.JobService
import org.springframework.stereotype.Component

// The assignment slice takes the jobs from the domain service of the job slice
@Component
class AssignmentJobAdapter(
    private val jobService: JobService,
) : JobPort {
    override fun findByCode(code: String): AssignmentJob? = jobService.findByCode(code)?.toAssignmentJob()

    override fun findAllByInternalIds(ids: Set<Long>): List<AssignmentJob> = jobService.findAllByInternalIds(ids).map { it.toAssignmentJob() }
}
