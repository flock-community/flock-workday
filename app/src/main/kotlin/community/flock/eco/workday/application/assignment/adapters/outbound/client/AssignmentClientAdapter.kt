package community.flock.eco.workday.application.assignment.adapters.outbound.client

import community.flock.eco.workday.application.assignment.domain.ports.ClientPort
import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.client.domain.services.ClientService
import org.springframework.stereotype.Component

// The assignment slice takes the clients from the domain service of the client slice
@Component
class AssignmentClientAdapter(
    private val clientService: ClientService,
) : ClientPort {
    override fun findByCode(code: String): Client? = clientService.findByCode(code)
}
