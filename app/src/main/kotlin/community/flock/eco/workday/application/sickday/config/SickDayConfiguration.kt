package community.flock.eco.workday.application.sickday.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.sickday.adapters.outbound.audit.SickDayAuditAdapter
import community.flock.eco.workday.application.sickday.adapters.outbound.database.SickDayPersistenceAdapter
import community.flock.eco.workday.application.sickday.adapters.outbound.mail.SickDayMailService
import community.flock.eco.workday.application.sickday.adapters.outbound.person.SickDayPersonAdapter
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SickDayConfiguration {
    @Bean
    fun sickDayService(
        sickDayPersistenceAdapter: SickDayPersistenceAdapter,
        sickDayPersonAdapter: SickDayPersonAdapter,
        sickDayMailService: SickDayMailService,
        applicationEventPublisher: ApplicationEventPublisherPort,
        sickDayAuditAdapter: SickDayAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = SickDayService(
        sickDayRepository = sickDayPersistenceAdapter,
        personPort = sickDayPersonAdapter,
        sickDayMailService = sickDayMailService,
        applicationEventPublisher = applicationEventPublisher,
        audit = sickDayAuditAdapter,
        transaction = transactionAdapter,
    )
}
