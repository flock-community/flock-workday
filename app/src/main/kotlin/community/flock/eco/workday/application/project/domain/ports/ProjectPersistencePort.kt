package community.flock.eco.workday.application.project.domain.ports

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.project.domain.model.Project
import community.flock.eco.workday.application.project.domain.model.ProjectForm

interface ProjectPersistencePort {
    fun findAll(pageable: Pageable): Page<Project>

    fun findByCode(code: String): Project?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): Project?

    fun findAllByInternalIds(ids: Set<Long>): List<Project>

    fun create(form: ProjectForm): Project

    /** Replaces the project with [code]; when there is none, a new project is created. */
    fun update(
        code: String,
        form: ProjectForm,
    ): Project

    fun deleteByCode(code: String)
}
