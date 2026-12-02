package community.flock.eco.workday.application.workday.config

import community.flock.eco.workday.application.assignment.adapters.outbound.database.AssignmentPersistenceAdapter
import community.flock.eco.workday.application.workday.adapters.outbound.database.WorkDayPersistenceAdapter
import community.flock.eco.workday.application.workday.adapters.outbound.mail.WorkDayMailService
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class WorkDayConfiguration {
    @Bean
    fun workDayService(
        workDayPersistenceAdapter: WorkDayPersistenceAdapter,
        assignmentPersistenceAdapter: AssignmentPersistenceAdapter,
        workDayMailService: WorkDayMailService,
    ) = WorkDayService(
        workDayRepository = workDayPersistenceAdapter,
        assignmentRepository = assignmentPersistenceAdapter,
        workDayMailService = workDayMailService,
    )
}
