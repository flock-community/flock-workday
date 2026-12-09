package community.flock.eco.workday.application.inbox.domain.services

import community.flock.eco.workday.application.inbox.domain.model.MessageId
import community.flock.eco.workday.application.inbox.domain.ports.EmailClassifierPort
import community.flock.eco.workday.application.inbox.domain.ports.IncomingEmailHandlerPort
import community.flock.eco.workday.application.inbox.domain.ports.MailboxPort
import community.flock.eco.workday.application.inbox.domain.ports.ProcessedEmailPersistencePort
import java.time.Clock
import java.time.Instant

class InboxService<ID : MessageId>(
    private val mailbox: MailboxPort<ID>,
    private val processedEmails: ProcessedEmailPersistencePort,
    private val classifier: EmailClassifierPort,
    private val handler: IncomingEmailHandlerPort,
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
            processedEmails.markProcessed(id, Instant.now(clock))
        }
        return newIds.size
    }
}
