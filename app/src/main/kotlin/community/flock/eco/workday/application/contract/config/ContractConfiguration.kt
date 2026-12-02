package community.flock.eco.workday.application.contract.config

import community.flock.eco.workday.application.contract.adapters.outbound.database.ContractPersistenceAdapter
import community.flock.eco.workday.application.contract.domain.services.ContractService
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ContractConfiguration {
    @Bean
    fun contractService(
        contractPersistenceAdapter: ContractPersistenceAdapter,
        personService: PersonService,
    ) = ContractService(
        contractRepository = contractPersistenceAdapter,
        personService = personService,
    )
}
