package community.flock.eco.workday.application.project.domain

import community.flock.eco.workday.application.common.domain.Page
import community.flock.eco.workday.application.common.domain.Pageable

class ProjectService(
    private val projectRepository: ProjectPersistencePort,
) {
    fun findAll(pageable: Pageable): Page<Project> = projectRepository.findAll(pageable)

    fun findByCode(code: String): Project? = projectRepository.findByCode(code)

    fun create(form: ProjectForm): Project = projectRepository.create(form)

    fun update(
        code: String,
        form: ProjectForm,
    ): Project = projectRepository.update(code, form)

    fun deleteByCode(code: String) = projectRepository.deleteByCode(code)
}
