package community.flock.eco.workday.application.client.mapper

import community.flock.eco.workday.application.client.domain.Client
import community.flock.eco.workday.application.client.domain.ClientForm
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Client as ClientApi
import community.flock.eco.workday.api.model.ClientForm as ClientFormApi
import community.flock.eco.workday.application.client.model.Client as ClientEntity

fun ClientEntity.toDomain(): Client =
    mapper {
        internalId = it.id
        // K-Mapper does not see properties the entity inherits, so those are mapped by hand.
        code = it.code
    }

/** A new entity for [this] form; pass the [id] of the row it replaces when updating. */
fun ClientForm.toEntity(id: Long = 0): ClientEntity = mapper { this.id = id }

fun Client.produce(): ClientApi = mapper { id = it.internalId }

fun ClientFormApi.consume(): ClientForm = mapper { name = it.name ?: "" }
