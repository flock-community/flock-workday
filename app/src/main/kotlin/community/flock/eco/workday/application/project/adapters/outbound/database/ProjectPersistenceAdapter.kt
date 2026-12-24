package community.flock.eco.workday.application.project.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.project.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.project.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.project.domain.model.Project
import community.flock.eco.workday.application.project.domain.model.ProjectForm
import community.flock.eco.workday.application.project.domain.ports.ProjectPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class ProjectPersistenceAdapter(
    private val projectRepository: ProjectRepository,
    private val entityManager: EntityManager,
) : ProjectPersistencePort {
    override fun findAll(pageable: Pageable): Page<Project> =
        projectRepository
            .findAll(pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findByCode(code: String): Project? = projectRepository.findByCode(code)?.toDomain()

    // It joins the transaction of the caller; without one there is nothing to hold the lock
    @Transactional
    override fun findByCodeForUpdate(code: String): Project? = projectRepository.findByCode(code)?.let(entityManager::locked)?.toDomain()

    override fun findAllByInternalIds(ids: Set<Long>): List<Project> =
        if (ids.isEmpty()) emptyList() else projectRepository.findAllById(ids).map { it.toDomain() }

    @Transactional
    override fun create(form: ProjectForm): Project =
        projectRepository
            .save(form.toEntity())
            .toDomain()

    @Transactional
    override fun update(
        code: String,
        form: ProjectForm,
    ): Project =
        projectRepository
            .save(projectRepository.findByCode(code)?.let { form.toEntity(it) } ?: form.toEntity())
            .toDomain()

    @Transactional
    override fun deleteByCode(code: String) = projectRepository.deleteByCode(code)
}
