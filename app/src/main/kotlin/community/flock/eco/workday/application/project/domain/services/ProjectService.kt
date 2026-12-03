package community.flock.eco.workday.application.project.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.project.domain.model.Project
import community.flock.eco.workday.application.project.domain.model.ProjectForm
import community.flock.eco.workday.application.project.domain.ports.ProjectPersistencePort

class ProjectService(
    private val projectRepository: ProjectPersistencePort,
) {
    fun findAll(pageable: Pageable): Page<Project> = projectRepository.findAll(pageable)

    fun findByCode(code: String): Project? = projectRepository.findByCode(code)

    /** The projects with one of the internal [ids], in one go; an id without a project is left out. */
    fun findAllByInternalIds(ids: Collection<Long>): List<Project> = projectRepository.findAllByInternalIds(ids.toSet())

    fun create(form: ProjectForm): Project = projectRepository.create(form)

    fun update(
        code: String,
        form: ProjectForm,
    ): Project = projectRepository.update(code, form)

    fun deleteByCode(code: String) = projectRepository.deleteByCode(code)
}
