package community.flock.eco.workday.application.event.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.event.adapters.outbound.audit.EventAuditAdapter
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
        eventRatingPersistenceAdapter: EventRatingPersistenceAdapter,
        eventPersonAdapter: EventPersonAdapter,
        applicationEventPublisher: ApplicationEventPublisherPort,
        eventAuditAdapter: EventAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = EventService(
        eventRepository = eventPersistenceAdapter,
        eventRatingRepository = eventRatingPersistenceAdapter,
        personPort = eventPersonAdapter,
        applicationEventPublisher = applicationEventPublisher,
        audit = eventAuditAdapter,
        transaction = transactionAdapter,
    )

    @Bean
    fun eventRatingService(
        eventRatingPersistenceAdapter: EventRatingPersistenceAdapter,
        eventPersistenceAdapter: EventPersistenceAdapter,
        eventPersonAdapter: EventPersonAdapter,
        eventAuditAdapter: EventAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = EventRatingService(
        eventRatingRepository = eventRatingPersistenceAdapter,
        eventRepository = eventPersistenceAdapter,
        personPort = eventPersonAdapter,
        audit = eventAuditAdapter,
        transaction = transactionAdapter,
    )

    @Bean
    fun hackDayAbsenceService(
        eventPersistenceAdapter: EventPersistenceAdapter,
        eventContractAdapter: EventContractAdapter,
        eventLeaveDayAdapter: EventLeaveDayAdapter,
        eventSickDayAdapter: EventSickDayAdapter,
        eventAuditAdapter: EventAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = HackDayAbsenceService(
        eventRepository = eventPersistenceAdapter,
        contractPort = eventContractAdapter,
        leaveDayPort = eventLeaveDayAdapter,
        sickDayPort = eventSickDayAdapter,
        audit = eventAuditAdapter,
        transaction = transactionAdapter,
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
