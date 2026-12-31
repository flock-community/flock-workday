package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.EmailJob
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail
import community.flock.eco.workday.application.aigentic.domain.model.KeptPage
import community.flock.eco.workday.application.aigentic.domain.ports.ClientPort
import community.flock.eco.workday.application.aigentic.domain.ports.JobExtractorPort
import community.flock.eco.workday.application.aigentic.domain.ports.JobPort

/**
 * Turns an assignment email into a job: the assignment agent reads the job out of the email and
 * the pages it links to, such as the request in the Stedin VMS, and it is created in the job slice.
 * When the browser agent kept the full text of the request, that text is the description, word for
 * word: what the assignment agent wrote is only used when no page was kept.
 */
class JobFromEmailService(
    private val extractor: JobExtractorPort,
    private val jobs: JobPort,
    private val clients: ClientPort,
    private val webSources: WebSourceService,
) {
    /**
     * Creates the job [email] asks for and gives its code, or null when the email asks for no concrete work.
     * The assignment agent reads it in a run with [trace].
     */
    fun createJob(
        email: IncomingEmail,
        trace: AgentTrace = AgentTrace.forEmail(email.messageId).child(AgentTrace.ASSIGNMENT_AGENT),
    ): String? {
        val known = clients.findAll()
        val links = webSources.reader()
        val job = extractor.extract(email, known, links, trace) ?: return null
        return jobs.create(job.withKeptPages(links.keptPages).sanitized(email, known.map { it.code }.toSet()))
    }

    private fun EmailJob.withKeptPages(pages: List<KeptPage>) =
        when (pages.size) {
            0 -> this
            1 -> copy(description = pages.single().text)
            else -> copy(description = pages.joinToString("\n\n") { "${it.title}\n${it.url}\n\n${it.text}" })
        }

    /**
     * The job slice refuses a job that ends before it starts, has a negative rate or a highest rate
     * below its lowest, or names a client that
     * does not exist. An agent can get those wrong, and a refused job would make the email fail on every
     * sync, so what is wrong is left out instead: the job is still created and can be corrected by hand.
     */
    private fun EmailJob.sanitized(
        email: IncomingEmail,
        knownClientCodes: Set<String>,
    ) = copy(
        title = title.trim().ifBlank { email.subject.trim() },
        description = description.trim().take(MAX_DESCRIPTION_LENGTH),
        endDate = endDate?.takeUnless { startDate != null && it.isBefore(startDate) },
        rateMin = rateMin?.takeUnless { it < 0 },
        rateMax = rateMax?.takeUnless { it < 0 || (rateMin != null && it < rateMin) },
        clientCode = clientCode?.takeIf { it in knownClientCodes },
        reference = reference?.trim()?.takeIf { it.isNotEmpty() }?.take(MAX_REFERENCE_LENGTH),
    )

    companion object {
        /** The description column of a job holds this many characters. */
        const val MAX_DESCRIPTION_LENGTH = 32_768

        /** The reference column of a job holds this many characters. */
        const val MAX_REFERENCE_LENGTH = 255
    }
}
