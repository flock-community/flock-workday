package community.flock.eco.workday.application.contract.config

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
    ) = ContractService(
        contractRepository = contractPersistenceAdapter,
        personPort = contractPersonAdapter,
    )
}
