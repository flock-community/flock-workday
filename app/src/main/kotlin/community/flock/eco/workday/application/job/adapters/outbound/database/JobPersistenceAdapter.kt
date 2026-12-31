package community.flock.eco.workday.application.job.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.job.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.job.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.ports.ClientPort
import community.flock.eco.workday.application.job.domain.ports.JobPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import community.flock.eco.workday.application.job.adapters.outbound.database.model.Job as JobEntity

// A job refers to its client by id only: the clients come from the client slice, through the
// client port of the job slice, loaded in one go for a list of jobs.
@Component
@Transactional
class JobPersistenceAdapter(
    private val jobRepository: JobRepository,
    private val clientPort: ClientPort,
    private val entityManager: EntityManager,
) : JobPersistencePort {
    override fun findAll(pageable: Pageable): Page<Job> =
        jobRepository
            .findPage(pageable.toEntity().unknownLast())
            .toDomainPageOf { it.toDomain() }

    override fun findByCode(code: String): Job? = jobRepository.findByCode(code)?.let { listOf(it).toDomain().single() }

    override fun findAllByInternalIds(ids: Set<Long>): List<Job> =
        if (ids.isEmpty()) emptyList() else jobRepository.findAllById(ids).toDomain()

    override fun findByCodeForUpdate(code: String): Job? =
        jobRepository.findByCode(code)?.let(entityManager::locked)?.let {
            listOf(it).toDomain().single()
        }

    override fun save(job: Job): Job = jobRepository.save(job.toEntity()).toDomain(job.client)

    override fun deleteByCode(code: String) = jobRepository.deleteByCode(code)

    /**
     * What is not known, such as when an old job was created, comes last in either direction;
     * PostgreSQL has it first in a descending order.
     */
    private fun PageRequest.unknownLast(): PageRequest = withSort(Sort.by(sort.map { it.nullsLast() }.toList()))

    /** The domain jobs of [this] entities, with their clients loaded in one go. */
    private fun List<JobEntity>.toDomain(): List<Job> {
        val ids = mapNotNull { it.clientId }.toSet()
        val clients = if (ids.isEmpty()) emptyMap() else clientPort.findAllByInternalIds(ids).associateBy { it.internalId }
        return map { it.toDomain(it.clientId?.let(clients::get)) }
    }
}
