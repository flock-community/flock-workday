package community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers

import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.model.AssignmentClient
import community.flock.eco.workday.application.assignment.domain.model.AssignmentJob
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPerson
import community.flock.eco.workday.application.assignment.domain.model.AssignmentProject
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment as AssignmentEntity

/** The domain assignment of [this] entity, with the [client], [person], [project] and [job] its ids refer to. */
fun AssignmentEntity.toDomain(
    client: AssignmentClient,
    person: AssignmentPerson,
    project: AssignmentProject?,
    job: AssignmentJob?,
): Assignment =
    mapper {
        internalId = it.id
        this.client = client
        this.person = person
        this.project = project
        this.job = job
    }

fun Assignment.toEntity(): AssignmentEntity =
    mapper {
        id = it.internalId
        clientId = it.client.internalId
        personId = it.person.internalId
        projectId = it.project?.internalId
        jobId = it.job?.internalId
    }
