package community.flock.eco.workday.application.contract.config

import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.contract.adapters.outbound.audit.ContractAuditAdapter
import community.flock.eco.workday.application.contract.adapters.outbound.database.ContractPersistenceAdapter
import community.flock.eco.workday.application.contract.adapters.outbound.person.ContractPersonAdapter
import community.flock.eco.workday.application.contract.domain.services.ContractService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ContractConfiguration {
    @Bean
    fun contractService(
        contractPersistenceAdapter: ContractPersistenceAdapter,
        contractPersonAdapter: ContractPersonAdapter,
        contractAuditAdapter: ContractAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = ContractService(
        contractRepository = contractPersistenceAdapter,
        personPort = contractPersonAdapter,
        audit = contractAuditAdapter,
        transaction = transactionAdapter,
    )
}
