package community.flock.eco.workday.application.assignment.adapters.outbound.client

import community.flock.eco.workday.application.assignment.domain.model.AssignmentClient
import community.flock.eco.workday.application.assignment.domain.ports.ClientPort
import community.flock.eco.workday.application.client.domain.services.ClientService
import org.springframework.stereotype.Component

// The assignment slice takes the clients from the domain service of the client slice
@Component
class AssignmentClientAdapter(
    private val clientService: ClientService,
) : ClientPort {
    override fun findByCode(code: String): AssignmentClient? = clientService.findByCode(code)?.toAssignmentClient()

    override fun findAllByInternalIds(ids: Set<Long>): List<AssignmentClient> =
        clientService.findAllByInternalIds(ids).map { it.toAssignmentClient() }
}
