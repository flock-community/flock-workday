package community.flock.eco.workday.application.project.mapper

import community.flock.eco.workday.application.project.domain.Project
import community.flock.eco.workday.application.project.domain.ProjectForm
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Project as ProjectApi
import community.flock.eco.workday.api.model.ProjectForm as ProjectFormApi
import community.flock.eco.workday.application.project.model.Project as ProjectEntity

fun ProjectEntity.toDomain(): Project =
    mapper {
        internalId = it.id
        // K-Mapper does not see properties the entity inherits, so those are mapped by hand.
        code = it.code
    }

/** A new entity for [this] form; pass the [id] of the row it replaces when updating. */
fun ProjectForm.toEntity(id: Long = 0): ProjectEntity = mapper { this.id = id }

fun Project.produce(): ProjectApi = mapper { id = it.internalId }

fun ProjectFormApi.consume(): ProjectForm = mapper { name = it.name ?: "" }
