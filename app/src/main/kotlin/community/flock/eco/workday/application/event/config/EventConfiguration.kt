package community.flock.eco.workday.application.event.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.contract.adapters.outbound.database.ContractPersistenceAdapter
import community.flock.eco.workday.application.event.adapters.outbound.database.EventPersistenceAdapter
import community.flock.eco.workday.application.event.adapters.outbound.database.EventRatingPersistenceAdapter
import community.flock.eco.workday.application.event.domain.services.EventRatingService
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import community.flock.eco.workday.application.event.domain.services.PeriodicReviewService
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter
import community.flock.eco.workday.application.sickday.adapters.outbound.database.SickDayPersistenceAdapter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class EventConfiguration {
    @Bean
    fun eventService(
        eventPersistenceAdapter: EventPersistenceAdapter,
        personPersistenceAdapter: PersonPersistenceAdapter,
        applicationEventPublisher: ApplicationEventPublisherPort,
    ) = EventService(
        eventRepository = eventPersistenceAdapter,
        personRepository = personPersistenceAdapter,
        applicationEventPublisher = applicationEventPublisher,
    )

    @Bean
    fun eventRatingService(
        eventRatingPersistenceAdapter: EventRatingPersistenceAdapter,
        eventPersistenceAdapter: EventPersistenceAdapter,
        personPersistenceAdapter: PersonPersistenceAdapter,
    ) = EventRatingService(
        eventRatingRepository = eventRatingPersistenceAdapter,
        eventRepository = eventPersistenceAdapter,
        personRepository = personPersistenceAdapter,
    )

    @Bean
    fun hackDayAbsenceService(
        eventPersistenceAdapter: EventPersistenceAdapter,
        contractPersistenceAdapter: ContractPersistenceAdapter,
        leaveDayPersistenceAdapter: LeaveDayPersistenceAdapter,
        sickDayPersistenceAdapter: SickDayPersistenceAdapter,
    ) = HackDayAbsenceService(
        eventRepository = eventPersistenceAdapter,
        contractRepository = contractPersistenceAdapter,
        leaveDayRepository = leaveDayPersistenceAdapter,
        sickDayRepository = sickDayPersistenceAdapter,
    )

    @Bean
    fun periodicReviewService(
        personPersistenceAdapter: PersonPersistenceAdapter,
        eventPersistenceAdapter: EventPersistenceAdapter,
    ) = PeriodicReviewService(
        personRepository = personPersistenceAdapter,
        eventRepository = eventPersistenceAdapter,
    )
}
