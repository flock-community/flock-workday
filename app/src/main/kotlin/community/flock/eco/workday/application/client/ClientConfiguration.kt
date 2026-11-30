package community.flock.eco.workday.application.client

import community.flock.eco.workday.domain.client.ClientService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ClientConfiguration {
    @Bean
    fun clientService(clientPersistenceAdapter: ClientPersistenceAdapter) = ClientService(clientPersistenceAdapter)
}
