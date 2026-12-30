package community.flock.eco.workday.application.job.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.model.JobForm
import community.flock.eco.workday.application.job.domain.model.JobInvalidInputException
import community.flock.eco.workday.application.job.domain.ports.AssignmentPort
import community.flock.eco.workday.application.job.domain.ports.AuditPort
import community.flock.eco.workday.application.job.domain.ports.ClientPort
import community.flock.eco.workday.application.job.domain.ports.CvPort
import community.flock.eco.workday.application.job.domain.ports.JobPersistencePort
import java.util.UUID

class JobService(
    private val jobRepository: JobPersistencePort,
    private val clientPort: ClientPort,
    private val assignmentPort: AssignmentPort,
    private val cvPort: CvPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun findAll(pageable: Pageable): Page<Job> = jobRepository.findAll(pageable)

    fun findByCode(code: String): Job? = jobRepository.findByCode(code)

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
     * rate and, when it names a client, an assignment or a CV, that has to exist. Presence and
     * shape of the fields are the contract's concern.
     */
    private fun JobForm.internalize(existing: Job? = null): Job {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw JobInvalidInputException("endDate may not be before startDate")
        }
        if (rate != null && rate < 0) {
            throw JobInvalidInputException("rate may not be negative")
        }
        val client =
            clientCode?.let { code ->
                clientPort.findByCode(code) ?: throw JobInvalidInputException("client $code does not exist")
            }
        val assignment =
            assignmentCode?.let { code ->
                assignmentPort.findByCode(code) ?: throw JobInvalidInputException("assignment $code does not exist")
            }
        val cv =
            cvCode?.let { code ->
                cvPort.findByCode(code) ?: throw JobInvalidInputException("cv $code does not exist")
            }
        return Job(
            internalId = existing?.internalId ?: 0,
            code = existing?.code ?: UUID.randomUUID().toString(),
            title = title.trim(),
            description = description.trim(),
            startDate = startDate,
            endDate = endDate,
            rate = rate,
            client = client,
            reference = reference?.trim()?.takeIf { it.isNotEmpty() },
            deadline = deadline,
            assignment = assignment,
            cv = cv,
        )
    }
}
