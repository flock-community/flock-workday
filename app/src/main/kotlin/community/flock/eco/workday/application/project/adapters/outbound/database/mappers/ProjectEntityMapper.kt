package community.flock.eco.workday.application.project.adapters.outbound.database.mappers

import community.flock.eco.workday.application.project.domain.model.Project
import community.flock.eco.workday.application.project.domain.model.ProjectForm
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.project.adapters.outbound.database.model.Project as ProjectEntity

fun ProjectEntity.toDomain(): Project =
    mapper {
        internalId = it.id
    }

/** A new entity for [this] form; pass the [id] of the row it replaces when updating. */
fun ProjectForm.toEntity(id: Long = 0): ProjectEntity = mapper { this.id = id }
