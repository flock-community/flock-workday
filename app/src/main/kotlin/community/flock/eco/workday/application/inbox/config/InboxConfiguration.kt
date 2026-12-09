package community.flock.eco.workday.application.inbox.config

import community.flock.eco.workday.application.config.properties.InboxProperties
import community.flock.eco.workday.application.inbox.adapters.outbound.aigentic.AigenticEmailClassifierAdapter
import community.flock.eco.workday.application.inbox.adapters.outbound.database.ProcessedEmailPersistenceAdapter
import community.flock.eco.workday.application.inbox.adapters.outbound.google.GmailMailboxAdapter
import community.flock.eco.workday.application.inbox.adapters.outbound.logging.LoggingIncomingEmailHandler
import community.flock.eco.workday.application.inbox.domain.services.InboxService
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@ConditionalOnProperty(prefix = "flock.eco.workday.inbox", name = ["enabled"], havingValue = "true")
class InboxConfiguration {
    @Bean
    fun inboxService(
        properties: InboxProperties,
        processedEmailPersistenceAdapter: ProcessedEmailPersistenceAdapter,
    ) = InboxService(
        mailbox = GmailMailboxAdapter(properties),
        processedEmails = processedEmailPersistenceAdapter,
        classifier = AigenticEmailClassifierAdapter(properties),
        handler = LoggingIncomingEmailHandler(),
    )
}
