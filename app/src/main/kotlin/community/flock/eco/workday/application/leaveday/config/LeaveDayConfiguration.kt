package community.flock.eco.workday.application.leaveday.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.leaveday.adapters.outbound.audit.LeaveDayAuditAdapter
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter
import community.flock.eco.workday.application.leaveday.adapters.outbound.mail.LeaveDayMailService
import community.flock.eco.workday.application.leaveday.adapters.outbound.person.LeaveDayPersonAdapter
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class LeaveDayConfiguration {
    @Bean
    fun leaveDayService(
        leaveDayPersistenceAdapter: LeaveDayPersistenceAdapter,
        leaveDayPersonAdapter: LeaveDayPersonAdapter,
        leaveDayMailService: LeaveDayMailService,
        applicationEventPublisher: ApplicationEventPublisherPort,
        leaveDayAuditAdapter: LeaveDayAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = LeaveDayService(
        leaveDayRepository = leaveDayPersistenceAdapter,
        personPort = leaveDayPersonAdapter,
        leaveDayMailService = leaveDayMailService,
        applicationEventPublisher = applicationEventPublisher,
        audit = leaveDayAuditAdapter,
        transaction = transactionAdapter,
    )
}
