package community.flock.eco.workday.application.email.config

import com.mailjet.client.ClientOptions
import com.mailjet.client.MailjetClient
import community.flock.eco.workday.application.config.properties.MailjetClientProperties
import community.flock.eco.workday.application.config.properties.MailjetTemplateProperties
import community.flock.eco.workday.application.config.properties.NotificationProperties
import community.flock.eco.workday.application.email.adapters.outbound.aggregation.WorkDayHoursAggregationAdapter
import community.flock.eco.workday.application.email.adapters.outbound.mailjet.DummyMailjetClient
import community.flock.eco.workday.application.email.adapters.outbound.mailjet.MailjetService
import community.flock.eco.workday.application.email.adapters.outbound.person.EmailPersonAdapter
import community.flock.eco.workday.application.email.domain.services.EmailService
import community.flock.eco.workday.application.email.domain.services.WorkDayReminderService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile

@Configuration
class EmailConfiguration {
    @Bean
    @Profile("!test & !develop")
    fun mailjetClient(mailjetClientProperties: MailjetClientProperties) =
        MailjetClient(
            ClientOptions
                .builder()
                .apiKey(mailjetClientProperties.apiKey)
                .apiSecretKey(mailjetClientProperties.apiSecretKey)
                .build(),
        )

    @Bean
    @Profile("test", "develop")
    fun dummyMailjetClient(): MailjetClient = DummyMailjetClient()

    @Bean
    fun emailService(
        mailjetService: MailjetService,
        notificationProperties: NotificationProperties,
    ) = EmailService(
        emailSendPort = mailjetService,
        notificationRecipient = notificationProperties.recipient,
    )

    @Bean
    fun workDayReminderService(
        workDayHoursAggregationAdapter: WorkDayHoursAggregationAdapter,
        emailPersonAdapter: EmailPersonAdapter,
        emailService: EmailService,
        mailjetTemplateProperties: MailjetTemplateProperties,
    ) = WorkDayReminderService(
        workDayHoursPort = workDayHoursAggregationAdapter,
        personPort = emailPersonAdapter,
        emailService = emailService,
        reminderTemplateId = mailjetTemplateProperties.reminderTemplateId,
    )
}
