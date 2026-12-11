package community.flock.eco.workday.application.aigentic.adapters.outbound.database

import community.flock.eco.workday.application.aigentic.adapters.outbound.database.model.ProcessedEmail
import community.flock.eco.workday.application.aigentic.adapters.outbound.database.model.ProcessedEmailId
import community.flock.eco.workday.application.aigentic.domain.model.MessageId
import community.flock.eco.workday.application.aigentic.domain.ports.ProcessedEmailPersistencePort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Component
@Transactional
class ProcessedEmailPersistenceAdapter(
    private val processedEmailRepository: ProcessedEmailRepository,
) : ProcessedEmailPersistencePort {
    override fun <ID : MessageId> findProcessedIds(messageIds: Collection<ID>): Set<ID> {
        if (messageIds.isEmpty()) return emptySet()
        val processed =
            processedEmailRepository
                .findAllByMessageIdValueIn(messageIds.map { it.value })
                .map { it.messageId.value }
                .toSet()
        return messageIds.filter { it.value in processed }.toSet()
    }

    override fun markProcessed(
        messageId: MessageId,
        processedAt: Instant,
    ) {
        processedEmailRepository.save(ProcessedEmail(ProcessedEmailId(messageId.value), processedAt))
    }
}
