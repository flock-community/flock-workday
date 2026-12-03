package community.flock.eco.workday.application.inbox.domain.ports

import community.flock.eco.workday.application.inbox.domain.model.MessageId
import java.time.Instant

interface ProcessedEmailPersistencePort {
    fun <ID : MessageId> findProcessedIds(messageIds: Collection<ID>): Set<ID>

    fun markProcessed(
        messageId: MessageId,
        processedAt: Instant,
    )
}
