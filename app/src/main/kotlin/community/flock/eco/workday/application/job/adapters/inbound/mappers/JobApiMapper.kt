package community.flock.eco.workday.application.job.adapters.inbound.mappers

import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Job as JobApi

fun Job.produce(): JobApi =
    mapper {
        id = it.internalId
        startDate = it.startDate?.toString()
        endDate = it.endDate?.toString()
    }
