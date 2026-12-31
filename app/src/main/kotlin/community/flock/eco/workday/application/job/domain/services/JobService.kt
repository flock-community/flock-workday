package community.flock.eco.workday.application.job.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.model.JobForm
import community.flock.eco.workday.application.job.domain.model.JobInvalidInputException
import community.flock.eco.workday.application.job.domain.ports.AuditPort
import community.flock.eco.workday.application.job.domain.ports.ClientPort
import community.flock.eco.workday.application.job.domain.ports.JobPersistencePort
import java.time.Instant
import java.util.UUID

class JobService(
    private val jobRepository: JobPersistencePort,
    private val clientPort: ClientPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun findAll(pageable: Pageable): Page<Job> = jobRepository.findAll(pageable)

    fun findByCode(code: String): Job? = jobRepository.findByCode(code)

    /** The jobs with one of the internal [ids], in one go; an id without a job is left out. */
    fun findAllByInternalIds(ids: Collection<Long>): List<Job> = jobRepository.findAllByInternalIds(ids.toSet())

    fun create(form: JobForm): Job =
        transaction.inTransaction {
            jobRepository.save(form.internalize()).also { audit.record(old = null, new = it) }
        }

    fun update(
        code: String,
        form: JobForm,
    ): Job? =
        transaction.inTransaction {
            jobRepository.findByCodeForUpdate(code)?.let { existing ->
                jobRepository.save(form.internalize(existing)).also { audit.record(old = existing, new = it) }
            }
        }

    fun deleteByCode(code: String) {
        transaction.inTransaction {
            jobRepository.findByCodeForUpdate(code)?.let { existing ->
                jobRepository.deleteByCode(code)
                audit.record(old = existing, new = null)
            }
        }
    }

    /**
     * Builds the job to persist. A job cannot end before it starts, does not pay a negative
     * rate or have a highest rate below its lowest and, when it names a client, that client has
     * to exist. Presence and shape of the fields are the contract's concern. An update keeps the
     * moment the job was created.
     */
    private fun JobForm.internalize(existing: Job? = null): Job {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw JobInvalidInputException("endDate may not be before startDate")
        }
        if (rateMin != null && rateMin < 0) {
            throw JobInvalidInputException("rateMin may not be negative")
        }
        if (rateMax != null && rateMax < 0) {
            throw JobInvalidInputException("rateMax may not be negative")
        }
        if (rateMin != null && rateMax != null && rateMax < rateMin) {
            throw JobInvalidInputException("rateMax may not be lower than rateMin")
        }
        val client =
            clientCode?.let { code ->
                clientPort.findByCode(code) ?: throw JobInvalidInputException("client $code does not exist")
            }
        return Job(
            internalId = existing?.internalId ?: 0,
            code = existing?.code ?: UUID.randomUUID().toString(),
            title = title.trim(),
            description = description.trim(),
            startDate = startDate,
            endDate = endDate,
            rateMin = rateMin,
            rateMax = rateMax,
            client = client,
            reference = reference?.trim()?.takeIf { it.isNotEmpty() },
            deadline = deadline,
            createdAt = if (existing == null) Instant.now() else existing.createdAt,
        )
    }
}
