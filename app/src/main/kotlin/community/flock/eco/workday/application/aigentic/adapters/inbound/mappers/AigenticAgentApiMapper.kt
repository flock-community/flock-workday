package community.flock.eco.workday.application.aigentic.adapters.inbound.mappers

import community.flock.eco.workday.application.aigentic.domain.model.AigenticAgent
import community.flock.eco.workday.api.model.AigenticAgent as AigenticAgentApi

fun AigenticAgent.produce(): AigenticAgentApi =
    AigenticAgentApi(
        key = key,
        name = title,
        description = description,
        usesLogins = usesLogins,
    )
