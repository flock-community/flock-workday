package community.flock.eco.workday.application.job.adapters.outbound.database.mappers

import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.model.JobClient
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.job.adapters.outbound.database.model.Job as JobEntity

/** The domain job of [this] entity, with the [client] its id refers to. */
fun JobEntity.toDomain(client: JobClient?): Job =
    mapper {
        internalId = it.id
        this.client = client
    }

fun Job.toEntity(): JobEntity =
    mapper {
        id = it.internalId
        clientId = it.client?.internalId
    }
