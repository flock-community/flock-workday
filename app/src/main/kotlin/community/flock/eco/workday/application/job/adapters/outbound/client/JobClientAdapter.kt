package community.flock.eco.workday.application.job.adapters.outbound.client

import community.flock.eco.workday.application.client.domain.services.ClientService
import community.flock.eco.workday.application.job.domain.model.JobClient
import community.flock.eco.workday.application.job.domain.ports.ClientPort
import org.springframework.stereotype.Component

// The job slice takes the clients from the domain service of the client slice
@Component
class JobClientAdapter(
    private val clientService: ClientService,
) : ClientPort {
    override fun findByCode(code: String): JobClient? = clientService.findByCode(code)?.toJobClient()

    override fun findAllByInternalIds(ids: Set<Long>): List<JobClient> = clientService.findAllByInternalIds(ids).map { it.toJobClient() }
}
