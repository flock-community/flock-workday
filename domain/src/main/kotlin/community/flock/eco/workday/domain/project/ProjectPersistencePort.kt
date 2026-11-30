package community.flock.eco.workday.domain.project

import community.flock.eco.workday.domain.common.Page
import community.flock.eco.workday.domain.common.Pageable

interface ProjectPersistencePort {
    fun findAll(pageable: Pageable): Page<Project>

    fun findByCode(code: String): Project?

    fun create(form: ProjectForm): Project

    /** Replaces the project with [code]; when there is none, a new project is created. */
    fun update(
        code: String,
        form: ProjectForm,
    ): Project

    fun deleteByCode(code: String)
}
