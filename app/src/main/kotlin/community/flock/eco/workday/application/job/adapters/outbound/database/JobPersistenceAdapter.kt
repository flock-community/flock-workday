package community.flock.eco.workday.application.job.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.job.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.job.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.ports.AssignmentPort
import community.flock.eco.workday.application.job.domain.ports.ClientPort
import community.flock.eco.workday.application.job.domain.ports.CvPort
import community.flock.eco.workday.application.job.domain.ports.JobPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import community.flock.eco.workday.application.job.adapters.outbound.database.model.Job as JobEntity

// A job refers to its client, assignment and CV by id only: they come from their own slices,
// through the ports of the job slice, loaded in one go for a list of jobs.
@Component
@Transactional
class JobPersistenceAdapter(
    private val jobRepository: JobRepository,
    private val clientPort: ClientPort,
    private val assignmentPort: AssignmentPort,
    private val cvPort: CvPort,
    private val entityManager: EntityManager,
) : JobPersistencePort {
    override fun findAll(pageable: Pageable): Page<Job> =
        jobRepository
            .findAll(pageable.toEntity())
            .toDomainPageOf { it.toDomain() }

    override fun findByCode(code: String): Job? = jobRepository.findByCode(code)?.let { listOf(it).toDomain().single() }

    override fun findByCodeForUpdate(code: String): Job? =
        jobRepository.findByCode(code)?.let(entityManager::locked)?.let {
            listOf(it).toDomain().single()
        }

    override fun save(job: Job): Job = jobRepository.save(job.toEntity()).toDomain(job.client, job.assignment, job.cv)

    override fun deleteByCode(code: String) = jobRepository.deleteByCode(code)

    /** The domain jobs of [this] entities, with their clients, assignments and CVs loaded in one go. */
    private fun List<JobEntity>.toDomain(): List<Job> {
        val clients = loadAll({ it.clientId }, clientPort::findAllByInternalIds).associateBy { it.internalId }
        val assignments = loadAll({ it.assignmentId }, assignmentPort::findAllByInternalIds).associateBy { it.internalId }
        val cvs = loadAll({ it.cvId }, cvPort::findAllByInternalIds).associateBy { it.internalId }
        return map {
            it.toDomain(
                client = it.clientId?.let(clients::get),
                assignment = it.assignmentId?.let(assignments::get),
                cv = it.cvId?.let(cvs::get),
            )
        }
    }

    /** What the ids that [id] gives for [this] jobs refer to; without any id nothing is loaded. */
    private fun <T> List<JobEntity>.loadAll(
        id: (JobEntity) -> Long?,
        load: (Set<Long>) -> List<T>,
    ): List<T> = mapNotNull(id).toSet().let { if (it.isEmpty()) emptyList() else load(it) }
}
