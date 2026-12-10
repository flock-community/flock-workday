package community.flock.eco.workday.application.job.adapters.outbound.database.mappers

import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.job.adapters.outbound.database.model.Job as JobEntity

fun JobEntity.toDomain(): Job =
    mapper {
        internalId = it.id
    }

fun Job.toEntity(): JobEntity =
    mapper {
        id = it.internalId
    }
