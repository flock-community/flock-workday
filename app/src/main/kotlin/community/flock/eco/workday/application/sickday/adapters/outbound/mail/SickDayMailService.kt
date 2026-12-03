package community.flock.eco.workday.application.sickday.adapters.outbound.mail

import community.flock.eco.workday.application.common.adapters.outbound.mail.toHumanReadable
import community.flock.eco.workday.application.config.properties.MailjetTemplateProperties
import community.flock.eco.workday.application.email.domain.services.EmailService
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.model.SickDayPerson
import community.flock.eco.workday.application.sickday.domain.ports.SickDayMailPort
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class SickDayMailService(
    private val emailService: EmailService,
    private val mailjetTemplateProperties: MailjetTemplateProperties,
) : SickDayMailPort {
    private val log: Logger = LoggerFactory.getLogger(SickDayMailService::class.java)

    override fun sendUpdate(sickDay: SickDay) {
        val recipient = sickDay.recipient()

        val subject =
            "Sick day update: " +
                "${sickDay.from.humanReadable()} to ${sickDay.to.humanReadable()} " +
                "- ${sickDay.description ?: "no description"}"
        val emailMessage =
            """
            |<p>Your sick day from ${sickDay.from.humanReadable()} to ${sickDay.to.humanReadable()} has been updated.<p>
            |${sickDay.html()}
            """.trimMargin()

        log.info("Email generated for SickDay update for ${recipient.email}")

        val templateVariables = emailService.createTemplateVariables(recipient.firstname, emailMessage)
        emailService.sendEmailMessage(
            personReceiveEmail = recipient.receiveEmail,
            recipientEmail = recipient.email,
            emailSubject = subject,
            templateVariables = templateVariables,
            templateId = mailjetTemplateProperties.updateTemplateId,
        )
    }

    override fun sendNotification(sickDay: SickDay) {
        val employee = sickDay.recipient()

        val subject = "Sick day update for ${employee.firstname}"
        val emailMessage =
            """
                |<p>A sick day has been added for ${employee.firstname}.</p>
                |${sickDay.html()}
            """.trimMargin()

        val templateVariables = emailService.createTemplateVariables(employee.firstname, emailMessage)

        log.info("Email generated for SickDay notification for ${employee.email}")

        emailService.sendEmailNotification(
            subject,
            templateVariables,
            mailjetTemplateProperties.notificationTemplateId,
        )
    }

    private fun SickDay.html() =
        // language=html
        """
        |<div>
        |    <p>Sick day state:</p>
        |    <ul>
        |        <li>Description: $description</li>
        |        <li>From: ${from.humanReadable()}</li>
        |        <li>Up to and including: ${to.humanReadable()}</li>
        |        <li>Total absence hours: $hours</li>
        |        <li>Status: $status</li>
        |    </ul>
        |</div>
        """.trimMargin()

    // A mail is about a sick day that was just saved, which has a person and a period
    private fun SickDay.recipient(): SickDayPerson = person ?: error("Sick day $code has no person")

    private fun LocalDate?.humanReadable(): String = this?.toHumanReadable() ?: error("Sick day has no period")
}
