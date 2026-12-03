package community.flock.eco.workday.application.event.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.event.adapters.outbound.contract.EventContractAdapter
import community.flock.eco.workday.application.event.adapters.outbound.database.EventPersistenceAdapter
import community.flock.eco.workday.application.event.adapters.outbound.database.EventRatingPersistenceAdapter
import community.flock.eco.workday.application.event.adapters.outbound.leaveday.EventLeaveDayAdapter
import community.flock.eco.workday.application.event.adapters.outbound.person.EventPersonAdapter
import community.flock.eco.workday.application.event.adapters.outbound.sickday.EventSickDayAdapter
import community.flock.eco.workday.application.event.domain.services.EventRatingService
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import community.flock.eco.workday.application.event.domain.services.PeriodicReviewService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class EventConfiguration {
    @Bean
    fun eventService(
        eventPersistenceAdapter: EventPersistenceAdapter,
        eventPersonAdapter: EventPersonAdapter,
        applicationEventPublisher: ApplicationEventPublisherPort,
    ) = EventService(
        eventRepository = eventPersistenceAdapter,
        personPort = eventPersonAdapter,
        applicationEventPublisher = applicationEventPublisher,
    )

    @Bean
    fun eventRatingService(
        eventRatingPersistenceAdapter: EventRatingPersistenceAdapter,
        eventPersistenceAdapter: EventPersistenceAdapter,
        eventPersonAdapter: EventPersonAdapter,
    ) = EventRatingService(
        eventRatingRepository = eventRatingPersistenceAdapter,
        eventRepository = eventPersistenceAdapter,
        personPort = eventPersonAdapter,
    )

    @Bean
    fun hackDayAbsenceService(
        eventPersistenceAdapter: EventPersistenceAdapter,
        eventContractAdapter: EventContractAdapter,
        eventLeaveDayAdapter: EventLeaveDayAdapter,
        eventSickDayAdapter: EventSickDayAdapter,
    ) = HackDayAbsenceService(
        eventRepository = eventPersistenceAdapter,
        contractPort = eventContractAdapter,
        leaveDayPort = eventLeaveDayAdapter,
        sickDayPort = eventSickDayAdapter,
    )

    @Bean
    fun periodicReviewService(
        eventPersonAdapter: EventPersonAdapter,
        eventContractAdapter: EventContractAdapter,
        eventPersistenceAdapter: EventPersistenceAdapter,
    ) = PeriodicReviewService(
        personPort = eventPersonAdapter,
        contractPort = eventContractAdapter,
        eventRepository = eventPersistenceAdapter,
    )
}
