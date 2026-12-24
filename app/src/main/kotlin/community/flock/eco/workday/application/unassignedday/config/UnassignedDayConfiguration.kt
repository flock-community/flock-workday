package community.flock.eco.workday.application.unassignedday.config

import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.unassignedday.adapters.outbound.audit.UnassignedDayAuditAdapter
import community.flock.eco.workday.application.unassignedday.adapters.outbound.database.UnassignedDayPersistenceAdapter
import community.flock.eco.workday.application.unassignedday.adapters.outbound.mail.UnassignedDayMailService
import community.flock.eco.workday.application.unassignedday.adapters.outbound.person.UnassignedDayPersonAdapter
import community.flock.eco.workday.application.unassignedday.domain.services.UnassignedDayService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UnassignedDayConfiguration {
    @Bean
    fun unassignedDayService(
        unassignedDayPersistenceAdapter: UnassignedDayPersistenceAdapter,
        unassignedDayPersonAdapter: UnassignedDayPersonAdapter,
        unassignedDayMailService: UnassignedDayMailService,
        unassignedDayAuditAdapter: UnassignedDayAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = UnassignedDayService(
        unassignedDayRepository = unassignedDayPersistenceAdapter,
        personPort = unassignedDayPersonAdapter,
        unassignedDayMailService = unassignedDayMailService,
        audit = unassignedDayAuditAdapter,
        transaction = transactionAdapter,
    )
}
