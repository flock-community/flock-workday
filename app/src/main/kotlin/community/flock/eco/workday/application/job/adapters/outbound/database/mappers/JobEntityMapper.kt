package community.flock.eco.workday.application.job.adapters.outbound.database.mappers

import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.model.JobAssignment
import community.flock.eco.workday.application.job.domain.model.JobClient
import community.flock.eco.workday.application.job.domain.model.JobCv
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.job.adapters.outbound.database.model.Job as JobEntity

/** The domain job of [this] entity, with the [client], [assignment] and [cv] its ids refer to. */
fun JobEntity.toDomain(
    client: JobClient?,
    assignment: JobAssignment?,
    cv: JobCv?,
): Job =
    mapper {
        internalId = it.id
        this.client = client
        this.assignment = assignment
        this.cv = cv
    }

fun Job.toEntity(): JobEntity =
    mapper {
        id = it.internalId
        clientId = it.client?.internalId
        assignmentId = it.assignment?.internalId
        cvId = it.cv?.internalId
    }
