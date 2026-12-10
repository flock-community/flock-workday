package community.flock.eco.workday.application.job.config

import community.flock.eco.workday.application.job.adapters.outbound.database.JobPersistenceAdapter
import community.flock.eco.workday.application.job.domain.services.JobService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class JobConfiguration {
    @Bean
    fun jobService(jobPersistenceAdapter: JobPersistenceAdapter) = JobService(jobPersistenceAdapter)
}
