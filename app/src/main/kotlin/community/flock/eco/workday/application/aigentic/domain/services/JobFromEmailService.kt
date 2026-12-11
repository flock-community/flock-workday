package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.EmailJob
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail
import community.flock.eco.workday.application.aigentic.domain.ports.ClientPort
import community.flock.eco.workday.application.aigentic.domain.ports.JobExtractorPort
import community.flock.eco.workday.application.aigentic.domain.ports.JobPort

/**
 * Turns an assignment email into a job: the assignment agent reads the job out of the email and
 * the pages it links to, such as the request in the Stedin VMS, and it is created in the job slice.
 */
class JobFromEmailService(
    private val extractor: JobExtractorPort,
    private val jobs: JobPort,
    private val clients: ClientPort,
    private val webSources: WebSourceService,
) {
    /** Creates the job [email] asks for and gives its code, or null when the email asks for no concrete work. */
    fun createJob(email: IncomingEmail): String? {
        val known = clients.findAll()
        val job = extractor.extract(email, known, webSources.reader()) ?: return null
        return jobs.create(job.sanitized(email, known.map { it.code }.toSet()))
    }

    /**
     * The job slice refuses a job that ends before it starts, has a negative rate or names a client that
     * does not exist. An agent can get those wrong, and a refused job would make the email fail on every
     * sync, so what is wrong is left out instead: the job is still created and can be corrected by hand.
     */
    private fun EmailJob.sanitized(
        email: IncomingEmail,
        knownClientCodes: Set<String>,
    ) = copy(
        title = title.trim().ifBlank { email.subject.trim() },
        description = description.trim(),
        endDate = endDate?.takeUnless { startDate != null && it.isBefore(startDate) },
        rate = rate?.takeUnless { it < 0 },
        clientCode = clientCode?.takeIf { it in knownClientCodes },
    )
}
