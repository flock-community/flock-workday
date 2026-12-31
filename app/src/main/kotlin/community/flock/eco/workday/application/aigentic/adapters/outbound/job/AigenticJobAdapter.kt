package community.flock.eco.workday.application.aigentic.adapters.outbound.job

import community.flock.eco.workday.application.aigentic.domain.model.EmailJob
import community.flock.eco.workday.application.aigentic.domain.ports.JobPort
import community.flock.eco.workday.application.job.domain.model.JobForm
import community.flock.eco.workday.application.job.domain.services.JobService
import org.springframework.stereotype.Component

// The aigentic slice creates its jobs with the domain service of the job slice
@Component
class AigenticJobAdapter(
    private val jobService: JobService,
) : JobPort {
    override fun create(job: EmailJob): String =
        jobService
            .create(
                JobForm(
                    title = job.title,
                    description = job.description,
                    startDate = job.startDate,
                    endDate = job.endDate,
                    rateMin = job.rateMin,
                    rateMax = job.rateMax,
                    clientCode = job.clientCode,
                    reference = job.reference,
                    deadline = job.deadline,
                ),
            ).code
}
