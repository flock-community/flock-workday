package community.flock.eco.workday.application.client.adapters.inbound.mappers

import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.client.domain.model.ClientForm
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Client as ClientApi
import community.flock.eco.workday.api.model.ClientForm as ClientFormApi

fun Client.produce(): ClientApi = mapper { id = it.internalId }

fun ClientFormApi.consume(): ClientForm = mapper { name = it.name ?: "" }
