package community.flock.eco.workday.application.client.config

import community.flock.eco.workday.application.client.domain.ClientService
import community.flock.eco.workday.application.client.repository.ClientPersistenceAdapter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ClientConfiguration {
    @Bean
    fun clientService(clientPersistenceAdapter: ClientPersistenceAdapter) = ClientService(clientPersistenceAdapter)
}
