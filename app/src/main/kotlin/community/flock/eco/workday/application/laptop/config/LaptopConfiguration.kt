package community.flock.eco.workday.application.laptop.config

import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.laptop.adapters.outbound.audit.LaptopAuditAdapter
import community.flock.eco.workday.application.laptop.adapters.outbound.database.LaptopPersistenceAdapter
import community.flock.eco.workday.application.laptop.adapters.outbound.person.LaptopPersonAdapter
import community.flock.eco.workday.application.laptop.domain.services.LaptopService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class LaptopConfiguration {
    @Bean
    fun laptopService(
        laptopPersistenceAdapter: LaptopPersistenceAdapter,
        laptopPersonAdapter: LaptopPersonAdapter,
        laptopAuditAdapter: LaptopAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = LaptopService(
        laptopRepository = laptopPersistenceAdapter,
        personPort = laptopPersonAdapter,
        audit = laptopAuditAdapter,
        transaction = transactionAdapter,
    )
}
