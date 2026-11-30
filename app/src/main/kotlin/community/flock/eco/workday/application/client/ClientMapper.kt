package community.flock.eco.workday.application.client

import community.flock.eco.workday.domain.client.Client
import community.flock.eco.workday.domain.client.ClientForm
import community.flock.kmapper.mapper
import java.util.UUID
import community.flock.eco.workday.api.model.Client as ClientApi
import community.flock.eco.workday.api.model.ClientForm as ClientFormApi
import community.flock.eco.workday.application.client.Client as ClientEntity

fun ClientEntity.toDomain(): Client = mapper { internalId = it.id }

/**
 * A new entity for [this] form; pass the [id] of the row it replaces when updating.
 * The code is set here because K-Mapper cannot fall back on a constructor default of a class in another file.
 */
fun ClientForm.toEntity(id: Long = 0): ClientEntity =
    mapper {
        this.id = id
        code = UUID.randomUUID().toString()
    }

fun Client.produce(): ClientApi = mapper { id = it.internalId }

fun ClientFormApi.consume(): ClientForm = mapper { name = it.name ?: "" }
