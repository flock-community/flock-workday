package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.AigenticClient
import community.flock.eco.workday.application.aigentic.domain.model.EmailJob
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail
import community.flock.eco.workday.application.aigentic.domain.model.LinkReader

/** The assignment agent: reads the job out of an assignment email, and out of the pages the email links to. */
fun interface JobExtractorPort {
    /**
     * The job [email] asks for, with one of [clients] when it is from one of them, or null when it
     * asks for no concrete work. The agent opens the links it needs with [links], in a run with [trace].
     */
    fun extract(
        email: IncomingEmail,
        clients: List<AigenticClient>,
        links: LinkReader,
        trace: AgentTrace,
    ): EmailJob?
}
