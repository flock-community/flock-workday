package community.flock.eco.workday.application.aigentic.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.GetAgents
import community.flock.eco.workday.application.aigentic.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.aigentic.domain.model.AigenticAgent
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.RestController

/** The agents there are, for the password manager, where the owner of a login chooses the agents that may use it. */
@RestController
class AgentController : GetAgents.Handler {
    @PreAuthorize("hasAuthority('PasswordAuthority.READ')")
    override suspend fun getAgents(request: GetAgents.Request): GetAgents.Response<*> =
        GetAgents.Response200(AigenticAgent.entries.map { it.produce() })
}
