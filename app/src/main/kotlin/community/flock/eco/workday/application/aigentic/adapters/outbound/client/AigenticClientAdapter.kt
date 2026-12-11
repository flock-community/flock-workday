package community.flock.eco.workday.application.aigentic.adapters.outbound.client

import community.flock.eco.workday.application.aigentic.domain.model.AigenticClient
import community.flock.eco.workday.application.aigentic.domain.ports.ClientPort
import community.flock.eco.workday.application.client.domain.services.ClientService
import org.springframework.stereotype.Component

// The aigentic slice takes the clients from the domain service of the client slice
@Component
class AigenticClientAdapter(
    private val clientService: ClientService,
) : ClientPort {
    override fun findAll(): List<AigenticClient> = clientService.findAll().map { AigenticClient(code = it.code, name = it.name) }
}
