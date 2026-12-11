package community.flock.eco.workday.application.aigentic.domain.services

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
            val category = classifier.classify(email)
            handler.handle(email, category)
            category.label?.let { mailbox.label(id, it) }
            // Last before the email is marked processed, so that a failure before it does not create the job twice
            if (category == EmailCategory.ASSIGNMENT) jobs.createJob(email)
            processedEmails.markProcessed(id, Instant.now(clock))
        }
        return newIds.size
    }
}
