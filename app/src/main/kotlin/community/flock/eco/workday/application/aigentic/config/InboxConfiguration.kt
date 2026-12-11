package community.flock.eco.workday.application.aigentic.config

import community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic.AigenticEmailClassifierAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic.AigenticJobExtractorAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic.AigenticStedinRequestAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.browser.BrowserlessClient
import community.flock.eco.workday.application.aigentic.adapters.outbound.browser.BrowserlessStedinVmsAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.browser.BrowserlessWebPageAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.client.AigenticClientAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.database.ProcessedEmailPersistenceAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.google.GmailMailboxAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.job.AigenticJobAdapter
import community.flock.eco.workday.application.aigentic.adapters.outbound.logging.LoggingIncomingEmailHandler
import community.flock.eco.workday.application.aigentic.adapters.outbound.password.AigenticPasswordAdapter
import community.flock.eco.workday.application.aigentic.domain.services.InboxService
import community.flock.eco.workday.application.aigentic.domain.services.JobFromEmailService
import community.flock.eco.workday.application.aigentic.domain.services.StedinRequestService
import community.flock.eco.workday.application.aigentic.domain.services.WebSourceService
import community.flock.eco.workday.application.config.properties.InboxProperties
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@ConditionalOnProperty(prefix = "flock.eco.workday.inbox", name = ["enabled"], havingValue = "true")
class InboxConfiguration {
    @Bean
    fun stedinRequestService(
        properties: InboxProperties,
        aigenticPasswordAdapter: AigenticPasswordAdapter,
    ) = StedinRequestService(
        passwords = aigenticPasswordAdapter,
        vms = BrowserlessStedinVmsAdapter(BrowserlessClient(properties)),
        extractor = AigenticStedinRequestAdapter(properties),
    )

    @Bean
    fun jobFromEmailService(
        properties: InboxProperties,
        stedinRequestService: StedinRequestService,
        aigenticJobAdapter: AigenticJobAdapter,
        aigenticClientAdapter: AigenticClientAdapter,
    ) = JobFromEmailService(
        extractor = AigenticJobExtractorAdapter(properties),
        jobs = aigenticJobAdapter,
        clients = aigenticClientAdapter,
        webSources = WebSourceService(BrowserlessWebPageAdapter(BrowserlessClient(properties)), stedinRequestService),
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
