package community.flock.eco.workday.application.project.adapters.outbound.database.mappers

import community.flock.eco.workday.application.project.domain.model.Project
import community.flock.eco.workday.application.project.domain.model.ProjectForm
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.project.adapters.outbound.database.model.Project as ProjectEntity

fun ProjectEntity.toDomain(): Project =
    mapper {
        internalId = it.id
    }

/** A new entity for [this] form, with a code of its own. */
fun ProjectForm.toEntity(): ProjectEntity = mapper { }

/** [this] form as the new content of [existing], which keeps its id and its code. */
fun ProjectForm.toEntity(existing: ProjectEntity): ProjectEntity =
    mapper {
        id = existing.id
        code = existing.code
    }
