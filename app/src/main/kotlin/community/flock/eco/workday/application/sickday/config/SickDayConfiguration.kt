package community.flock.eco.workday.application.sickday.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.sickday.adapters.outbound.database.SickDayPersistenceAdapter
import community.flock.eco.workday.application.sickday.adapters.outbound.mail.SickDayMailService
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SickDayConfiguration {
    @Bean
    fun sickDayService(
        sickDayPersistenceAdapter: SickDayPersistenceAdapter,
        personService: PersonService,
        sickDayMailService: SickDayMailService,
        applicationEventPublisher: ApplicationEventPublisherPort,
    ) = SickDayService(
        sickDayRepository = sickDayPersistenceAdapter,
        personService = personService,
        sickDayMailService = sickDayMailService,
        applicationEventPublisher = applicationEventPublisher,
    )
}
