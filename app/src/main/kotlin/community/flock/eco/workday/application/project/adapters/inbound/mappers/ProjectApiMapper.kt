package community.flock.eco.workday.application.project.adapters.inbound.mappers

import community.flock.eco.workday.application.project.domain.model.Project
import community.flock.eco.workday.application.project.domain.model.ProjectForm
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Project as ProjectApi
import community.flock.eco.workday.api.model.ProjectForm as ProjectFormApi

fun Project.produce(): ProjectApi = mapper { id = it.internalId }

fun ProjectFormApi.consume(): ProjectForm = mapper { name = it.name ?: "" }
