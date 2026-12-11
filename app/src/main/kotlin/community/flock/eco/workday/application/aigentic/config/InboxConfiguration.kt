package community.flock.eco.workday.application.aigentic.config

import community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic.AigenticBrowserAgentAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic.AigenticEmailClassifierAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic.AigenticJobExtractorAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.browser.PlaywrightBrowserAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.client.AigenticClientAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.database.ProcessedEmailPersistenceAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.google.GmailMailboxAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.job.AigenticJobAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.logging.LoggingIncomingEmailHandler
import community.flock.eco.workday.application.aigentic.adapters.outbound.password.AigenticPasswordAdapter
import community.flock.eco.workday.application.aigentic.domain.services.BrowserService
import community.flock.eco.workday.application.aigentic.domain.services.InboxService
import community.flock.eco.workday.application.aigentic.domain.services.JobFromEmailService
import community.flock.eco.workday.application.aigentic.domain.services.WebSourceService
import community.flock.eco.workday.application.config.properties.InboxProperties
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@ConditionalOnProperty(prefix = "flock.eco.workday.inbox", name = ["enabled"], havingValue = "true")
class InboxConfiguration {
    @Bean
    fun browserService(
        properties: InboxProperties,
        aigenticPasswordAdapter: AigenticPasswordAdapter,
    ) = BrowserService(
        browser = PlaywrightBrowserAdapter(properties),
        agent = AigenticBrowserAgentAdapter(properties),
        passwords = aigenticPasswordAdapter,
    )

    @Bean
    fun jobFromEmailService(
        properties: InboxProperties,
        browserService: BrowserService,
        aigenticJobAdapter: AigenticJobAdapter,
        aigenticClientAdapter: AigenticClientAdapter,
    ) = JobFromEmailService(
        extractor = AigenticJobExtractorAdapter(properties),
        jobs = aigenticJobAdapter,
        clients = aigenticClientAdapter,
        webSources = WebSourceService(browserService),
    )

    @Bean
    fun inboxService(
        properties: InboxProperties,
        processedEmailPersistenceAdapter: ProcessedEmailPersistenceAdapter,
        jobFromEmailService: JobFromEmailService,
    ) = InboxService(
        mailbox = GmailMailboxAdapter(properties),
        processedEmails = processedEmailPersistenceAdapter,
        classifier = AigenticEmailClassifierAdapter(properties),
        handler = LoggingIncomingEmailHandler(),
        jobs = jobFromEmailService,
    )
}
