package community.flock.eco.workday.application.leaveday.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter
import community.flock.eco.workday.application.leaveday.adapters.outbound.mail.LeaveDayMailService
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class LeaveDayConfiguration {
    @Bean
    fun leaveDayService(
        leaveDayPersistenceAdapter: LeaveDayPersistenceAdapter,
        personService: PersonService,
        leaveDayMailService: LeaveDayMailService,
        applicationEventPublisher: ApplicationEventPublisherPort,
    ) = LeaveDayService(
        leaveDayRepository = leaveDayPersistenceAdapter,
        personService = personService,
        leaveDayMailService = leaveDayMailService,
        applicationEventPublisher = applicationEventPublisher,
    )
}
