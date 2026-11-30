package community.flock.eco.workday.domain.project

import community.flock.eco.workday.domain.common.Page
import community.flock.eco.workday.domain.common.Pageable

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
