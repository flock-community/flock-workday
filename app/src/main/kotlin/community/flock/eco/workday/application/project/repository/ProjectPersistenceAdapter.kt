package community.flock.eco.workday.application.project.repository

import community.flock.eco.workday.application.common.domain.Page
import community.flock.eco.workday.application.common.domain.Pageable
import community.flock.eco.workday.application.common.mapper.toDomainPage
import community.flock.eco.workday.application.common.mapper.toEntity
import community.flock.eco.workday.application.project.domain.Project
import community.flock.eco.workday.application.project.domain.ProjectForm
import community.flock.eco.workday.application.project.domain.ProjectPersistencePort
import community.flock.eco.workday.application.project.mapper.toDomain
import community.flock.eco.workday.application.project.mapper.toEntity
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class ProjectPersistenceAdapter(
    private val projectRepository: ProjectRepository,
) : ProjectPersistencePort {
    override fun findAll(pageable: Pageable): Page<Project> =
        projectRepository
            .findAll(pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findByCode(code: String): Project? = projectRepository.findByCode(code)?.toDomain()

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
            .save(form.toEntity(projectRepository.findByCode(code)?.id ?: 0))
            .toDomain()

    @Transactional
    override fun deleteByCode(code: String) = projectRepository.deleteByCode(code)
}
