package community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers

import community.flock.eco.workday.application.assignment.adapters.outbound.client.toAssignmentClient
import community.flock.eco.workday.application.assignment.adapters.outbound.person.toAssignmentPerson
import community.flock.eco.workday.application.assignment.adapters.outbound.project.toAssignmentProject
import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.client.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.project.adapters.outbound.database.mappers.toDomain
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment as AssignmentEntity
import community.flock.eco.workday.application.client.adapters.outbound.database.model.Client as ClientEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity
import community.flock.eco.workday.application.project.adapters.outbound.database.model.Project as ProjectEntity

fun AssignmentEntity.toDomain(): Assignment =
    mapper {
        internalId = it.id
        client = it.client.toDomain().toAssignmentClient()
        person = it.person.toDomain().toAssignmentPerson()
        project = it.project?.toDomain()?.toAssignmentProject()
    }

/** The entity to save for [this] assignment; [client], [person] and [project] are the entities it refers to. */
fun Assignment.toEntity(
    client: ClientEntity,
    person: PersonEntity,
    project: ProjectEntity?,
): AssignmentEntity =
    mapper {
        id = it.internalId
        this.client = client
        this.person = person
        this.project = project
    }
