package community.flock.eco.workday.application.cv.adapters.outbound.job

import community.flock.eco.workday.application.cv.domain.model.CvJob
import community.flock.eco.workday.application.cv.domain.ports.JobPort
import community.flock.eco.workday.application.job.domain.services.JobService
import org.springframework.stereotype.Component

// The cv slice takes the jobs from the domain service of the job slice
@Component
class CvJobAdapter(
    private val jobService: JobService,
) : JobPort {
    override fun findByCode(code: String): CvJob? = jobService.findByCode(code)?.toCvJob()

    override fun findAllByInternalIds(ids: Set<Long>): List<CvJob> = jobService.findAllByInternalIds(ids).map { it.toCvJob() }
}
