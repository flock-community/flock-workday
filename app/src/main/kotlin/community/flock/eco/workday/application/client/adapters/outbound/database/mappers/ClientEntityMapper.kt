package community.flock.eco.workday.application.client.adapters.outbound.database.mappers

import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.client.domain.model.ClientForm
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.client.adapters.outbound.database.model.Client as ClientEntity

fun ClientEntity.toDomain(): Client =
    mapper {
        internalId = it.id
    }

/** A new entity for [this] form, with a code of its own. */
fun ClientForm.toEntity(): ClientEntity = mapper { }

/** [this] form as the new content of [existing], which keeps its id and its code. */
fun ClientForm.toEntity(existing: ClientEntity): ClientEntity =
    mapper {
        id = existing.id
        code = existing.code
    }
