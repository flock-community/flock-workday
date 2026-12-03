package community.flock.eco.workday.application.aggregation.adapters.outbound.client

import community.flock.eco.workday.application.aggregation.domain.model.Client
import community.flock.eco.workday.application.aggregation.domain.ports.ClientPort
import community.flock.eco.workday.application.client.domain.services.ClientService
import org.springframework.stereotype.Component

// The aggregation slice takes the clients from the domain service of the client slice
@Component
class AggregationClientAdapter(
    private val clientService: ClientService,
) : ClientPort {
    override fun findAll(): List<Client> = clientService.findAll().map { Client(it.internalId, it.code, it.name) }
}
