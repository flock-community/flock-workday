package community.flock.eco.workday.application.client.config

import community.flock.eco.workday.application.client.adapters.outbound.audit.ClientAuditAdapter
import community.flock.eco.workday.application.client.adapters.outbound.database.ClientPersistenceAdapter
import community.flock.eco.workday.application.client.domain.services.ClientService
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ClientConfiguration {
    @Bean
    fun clientService(
        clientPersistenceAdapter: ClientPersistenceAdapter,
        clientAuditAdapter: ClientAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = ClientService(
        clientRepository = clientPersistenceAdapter,
        audit = clientAuditAdapter,
        transaction = transactionAdapter,
    )
}
