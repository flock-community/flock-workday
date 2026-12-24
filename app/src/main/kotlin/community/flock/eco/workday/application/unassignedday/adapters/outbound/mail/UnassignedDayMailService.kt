package community.flock.eco.workday.application.unassignedday.adapters.outbound.mail

import community.flock.eco.workday.application.common.adapters.outbound.mail.toHumanReadable
import community.flock.eco.workday.application.config.properties.MailjetTemplateProperties
import community.flock.eco.workday.application.email.domain.services.EmailService
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay
import community.flock.eco.workday.application.unassignedday.domain.ports.UnassignedDayMailPort
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class UnassignedDayMailService(
    private val emailService: EmailService,
    private val mailjetTemplateProperties: MailjetTemplateProperties,
) : UnassignedDayMailPort {
    private val log: Logger = LoggerFactory.getLogger(UnassignedDayMailService::class.java)

    override fun sendUpdate(unassignedDay: UnassignedDay) {
        val recipient = unassignedDay.person
        val period = "${unassignedDay.from.toHumanReadable()} to ${unassignedDay.to.toHumanReadable()}"
        val subject = "Unassigned update: $period - ${unassignedDay.description ?: "no description"}"
        val emailMessage =
            """
            |<p>Your unassigned days from $period have been updated.</p>
            |${unassignedDay.html()}
            """.trimMargin()

        log.info("Email generated for unassigned update for ${recipient.email}")

        emailService.sendEmailMessage(
            personReceiveEmail = recipient.receiveEmail,
            recipientEmail = recipient.email,
            emailSubject = subject,
            templateVariables = emailService.createTemplateVariables(recipient.firstname, emailMessage),
            templateId = mailjetTemplateProperties.updateTemplateId,
        )
    }

    override fun sendNotification(unassignedDay: UnassignedDay) {
        val employee = unassignedDay.person
        val emailMessage =
            """
            |<p>Unassigned days have been added for ${employee.firstname}.</p>
            |${unassignedDay.html()}
            """.trimMargin()

        log.info("Email generated for unassigned notification for ${employee.email}")

        emailService.sendEmailNotification(
            "Unassigned update for ${employee.firstname}",
            emailService.createTemplateVariables(employee.firstname, emailMessage),
            mailjetTemplateProperties.notificationTemplateId,
        )
    }

    private fun UnassignedDay.html() =
        // language=html
        """
        |<div>
        |    <p>Unassigned days state:</p>
        |    <ul>
        |        <li>Description: ${description ?: "no description"}</li>
        |        <li>From: ${from.toHumanReadable()}</li>
        |        <li>Up to and including: ${to.toHumanReadable()}</li>
        |        <li>Total hours: $hours</li>
        |        <li>Status: $status</li>
        |    </ul>
        |</div>
        """.trimMargin()
}
