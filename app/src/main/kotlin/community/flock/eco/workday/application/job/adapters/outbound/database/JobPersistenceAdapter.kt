package community.flock.eco.workday.application.job.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.job.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.job.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.ports.JobPersistencePort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional
class JobPersistenceAdapter(
    private val jobRepository: JobRepository,
) : JobPersistencePort {
    override fun findAll(pageable: Pageable): Page<Job> =
        jobRepository
            .findAll(pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findByCode(code: String): Job? = jobRepository.findByCode(code)?.toDomain()

    override fun save(job: Job): Job = jobRepository.save(job.toEntity()).toDomain()

    override fun deleteByCode(code: String) = jobRepository.deleteByCode(code)
}
