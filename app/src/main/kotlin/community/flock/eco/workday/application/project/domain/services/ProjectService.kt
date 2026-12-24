package community.flock.eco.workday.application.project.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.project.domain.model.Project
import community.flock.eco.workday.application.project.domain.model.ProjectForm
import community.flock.eco.workday.application.project.domain.ports.AuditPort
import community.flock.eco.workday.application.project.domain.ports.ProjectPersistencePort

class ProjectService(
    private val projectRepository: ProjectPersistencePort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun findAll(pageable: Pageable): Page<Project> = projectRepository.findAll(pageable)

    fun findByCode(code: String): Project? = projectRepository.findByCode(code)

    /** The projects with one of the internal [ids], in one go; an id without a project is left out. */
    fun findAllByInternalIds(ids: Collection<Long>): List<Project> = projectRepository.findAllByInternalIds(ids.toSet())

    fun create(form: ProjectForm): Project =
        transaction.inTransaction {
            projectRepository.create(form).also { audit.record(old = null, new = it) }
        }

    fun update(
        code: String,
        form: ProjectForm,
    ): Project =
        transaction.inTransaction {
            val existing = projectRepository.findByCodeForUpdate(code)
            projectRepository.update(code, form).also { audit.record(old = existing, new = it) }
        }

    fun deleteByCode(code: String) {
        transaction.inTransaction {
            projectRepository.findByCodeForUpdate(code)?.let { existing ->
                projectRepository.deleteByCode(code)
                audit.record(old = existing, new = null)
            }
        }
    }
}
