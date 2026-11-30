package community.flock.eco.workday.application.project

import community.flock.eco.workday.domain.project.Project
import community.flock.eco.workday.domain.project.ProjectForm
import community.flock.kmapper.mapper
import java.util.UUID
import community.flock.eco.workday.api.model.Project as ProjectApi
import community.flock.eco.workday.api.model.ProjectForm as ProjectFormApi
import community.flock.eco.workday.application.project.Project as ProjectEntity

fun ProjectEntity.toDomain(): Project = mapper { internalId = it.id }

/**
 * A new entity for [this] form; pass the [id] of the row it replaces when updating.
 * The code is set here because K-Mapper cannot fall back on a constructor default of a class in another file.
 */
fun ProjectForm.toEntity(id: Long = 0): ProjectEntity =
    mapper {
        this.id = id
        code = UUID.randomUUID().toString()
    }

fun Project.produce(): ProjectApi = mapper { id = it.internalId }

fun ProjectFormApi.consume(): ProjectForm = mapper { name = it.name ?: "" }
