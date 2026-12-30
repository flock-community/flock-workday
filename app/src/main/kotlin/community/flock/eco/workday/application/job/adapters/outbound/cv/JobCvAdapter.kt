package community.flock.eco.workday.application.job.adapters.outbound.cv

import community.flock.eco.workday.application.cv.domain.services.CvService
import community.flock.eco.workday.application.job.domain.model.JobCv
import community.flock.eco.workday.application.job.domain.ports.CvPort
import org.springframework.stereotype.Component

// The job slice takes the CVs from the domain service of the cv slice
@Component
class JobCvAdapter(
    private val cvService: CvService,
) : CvPort {
    override fun findByCode(code: String): JobCv? = cvService.findByCode(code)?.toJobCv()

    override fun findAllByInternalIds(ids: Set<Long>): List<JobCv> =
        cvService.findAllByInternalIds(ids).map { it.toJobCv() }
}
