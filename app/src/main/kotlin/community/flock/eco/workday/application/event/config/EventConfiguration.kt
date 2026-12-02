package community.flock.eco.workday.application.event.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.contract.domain.services.ContractService
import community.flock.eco.workday.application.event.adapters.outbound.database.EventPersistenceAdapter
import community.flock.eco.workday.application.event.adapters.outbound.database.EventRatingPersistenceAdapter
import community.flock.eco.workday.application.event.domain.services.EventRatingService
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import community.flock.eco.workday.application.event.domain.services.PeriodicReviewService
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class EventConfiguration {
    @Bean
    fun eventService(
        eventPersistenceAdapter: EventPersistenceAdapter,
        personService: PersonService,
        applicationEventPublisher: ApplicationEventPublisherPort,
    ) = EventService(
        eventRepository = eventPersistenceAdapter,
        personService = personService,
        applicationEventPublisher = applicationEventPublisher,
    )

    @Bean
    fun eventRatingService(
        eventRatingPersistenceAdapter: EventRatingPersistenceAdapter,
        eventPersistenceAdapter: EventPersistenceAdapter,
        personService: PersonService,
    ) = EventRatingService(
        eventRatingRepository = eventRatingPersistenceAdapter,
        eventRepository = eventPersistenceAdapter,
        personService = personService,
    )

    @Bean
    fun hackDayAbsenceService(
        eventPersistenceAdapter: EventPersistenceAdapter,
        contractService: ContractService,
        leaveDayService: LeaveDayService,
        sickDayService: SickDayService,
    ) = HackDayAbsenceService(
        eventRepository = eventPersistenceAdapter,
        contractService = contractService,
        leaveDayService = leaveDayService,
        sickDayService = sickDayService,
    )

    @Bean
    fun periodicReviewService(
        personService: PersonService,
        eventPersistenceAdapter: EventPersistenceAdapter,
    ) = PeriodicReviewService(
        personService = personService,
        eventRepository = eventPersistenceAdapter,
    )
}
