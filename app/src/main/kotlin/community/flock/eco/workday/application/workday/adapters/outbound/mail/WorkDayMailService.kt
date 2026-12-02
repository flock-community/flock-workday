package community.flock.eco.workday.application.workday.adapters.outbound.mail

import community.flock.eco.workday.application.common.adapters.outbound.mail.toHumanReadable
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.config.properties.MailjetTemplateProperties
import community.flock.eco.workday.application.email.domain.services.EmailService
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.ports.WorkDayMailPort
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.stereotype.Service
import java.time.YearMonth
import java.time.format.TextStyle

@Service
class WorkDayMailService(
    private val emailService: EmailService,
    private val mailjetTemplateProperties: MailjetTemplateProperties,
) : WorkDayMailPort {
    private val log: Logger = LoggerFactory.getLogger(WorkDayMailService::class.java)

    override fun sendUpdate(workDay: WorkDay) {
        val recipient = workDay.assignment.person

        val subject =
            "Workday update: ${workDay.from.toHumanReadable()} to ${workDay.to.toHumanReadable()} at ${workDay.assignment.client.name}"
        val emailMessage =
            """
            |<p>Your workday at ${workDay.assignment.client.name} has been updated.<p>
            |${workDay.html()}
            """.trimMargin()

        log.info("Email generated for workday update to ${recipient.email}")

        val templateVariables =
            emailService.createTemplateVariables(recipient.firstname, emailMessage)
        emailService.sendEmailMessage(
            personReceiveEmail = recipient.receiveEmail,
            recipientEmail = recipient.email,
            emailSubject = subject,
            templateVariables = templateVariables,
            templateId = mailjetTemplateProperties.updateTemplateId,
        )
    }

    // Only a requested work day is announced; an update by an administrator to another status is not
    override fun sendNotification(workDay: WorkDay) {
        if (workDay.status == ApprovalStatus.REQUESTED) {
            val employee = workDay.assignment.person
            val month = YearMonth.from(workDay.from).month.getDisplayName(TextStyle.FULL, LocaleContextHolder.getLocale())

            val subject = "Workday update for ${employee.firstname} (${workDay.assignment.client.name}) in $month"
            val emailMessage =
                """
                |<p>There is an update from ${employee.firstname} regarding the hours worked in $month.</p>
                |${workDay.html()}
                """.trimMargin()
            val templateVariables = emailService.createTemplateVariables(employee.firstname, emailMessage)

            log.info("Email generated for workday notification (to notification email)")

            emailService.sendEmailNotification(
                subject,
                templateVariables,
                mailjetTemplateProperties.notificationTemplateId,
            )
        }
    }

    private fun WorkDay.html() =
        // language=html
        """
        |<div>
        |    <p>Workday state</p>
        |    <ul>
        |        <li>Client: ${assignment.client.name}</li>
        |        <li>Role: ${assignment.role ?: "-"}</li>
        |        <li>Project: ${assignment.project?.name ?: "-"}</li>
        |        <li>From: ${from.toHumanReadable()}</li>
        |        <li>Up to and including: ${to.toHumanReadable()}</li>
        |        <li>Total worked hours: $hours</li>
        |        <li>Status: $status</li>
        |    </ul>
        |</div>
        """.trimMargin()
}
