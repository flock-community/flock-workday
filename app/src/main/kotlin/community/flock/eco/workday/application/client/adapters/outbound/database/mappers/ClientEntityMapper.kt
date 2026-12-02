package community.flock.eco.workday.application.client.adapters.outbound.database.mappers

import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.client.domain.model.ClientForm
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.client.adapters.outbound.database.model.Client as ClientEntity

fun ClientEntity.toDomain(): Client =
    mapper {
        internalId = it.id
    }

/** A new entity for [this] form; pass the [id] of the row it replaces when updating. */
fun ClientForm.toEntity(id: Long = 0): ClientEntity = mapper { this.id = id }
