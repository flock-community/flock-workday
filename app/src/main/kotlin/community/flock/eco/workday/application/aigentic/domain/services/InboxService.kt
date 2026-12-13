package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.EmailCategory
import community.flock.eco.workday.application.aigentic.domain.model.MessageId
import community.flock.eco.workday.application.aigentic.domain.ports.EmailClassifierPort
import community.flock.eco.workday.application.aigentic.domain.ports.IncomingEmailHandlerPort
import community.flock.eco.workday.application.aigentic.domain.ports.MailboxPort
import community.flock.eco.workday.application.aigentic.domain.ports.ProcessedEmailPersistencePort
import java.time.Clock
import java.time.Instant

class InboxService<ID : MessageId>(
    private val mailbox: MailboxPort<ID>,
    private val processedEmails: ProcessedEmailPersistencePort,
    private val classifier: EmailClassifierPort,
    private val handler: IncomingEmailHandlerPort,
    private val jobs: JobFromEmailService,
    private val clock: Clock = Clock.systemUTC(),
) {
    fun sync(): Int {
        val ids = mailbox.listMessageIds()
        val processed = processedEmails.findProcessedIds(ids)
        val newIds = ids.filterNot { it in processed }.reversed()
        newIds.forEach { id ->
            val email = mailbox.fetch(id)
            // The runs of the agents for this email refer to each other through the trace of the email
            val trace = AgentTrace.forEmail(id)
            val category = classifier.classify(email, trace.child(AgentTrace.INBOX_CLASSIFIER))
            handler.handle(email, category)
            category.label?.let { mailbox.label(id, it) }
            // Last before the email is marked processed, so that a failure before it does not create the job twice
            if (category == EmailCategory.JOB) jobs.createJob(email, trace.child(AgentTrace.ASSIGNMENT_AGENT))
            processedEmails.markProcessed(id, Instant.now(clock))
        }
        return newIds.size
    }
}
