package community.flock.eco.workday.application.workday.adapters.outbound.mail

import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.anAssignment
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.config.properties.MailjetTemplateProperties
import community.flock.eco.workday.application.email.domain.services.EmailService
import community.flock.eco.workday.application.workday.adapters.outbound.assignment.toWorkDayAssignment
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.model.WorkDaySheet
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.UUID

class WorkDayMailServiceTest {
    private val emailService: EmailService = mockk(relaxed = true)
    private val mailjetTemplateProperties: MailjetTemplateProperties = mockk()

    private val service = WorkDayMailService(emailService, mailjetTemplateProperties)

    private val aWorkday =
        WorkDay(
            internalId = 5,
            code = UUID.randomUUID().toString(),
            hours = 40.0,
            days = null,
            from = LocalDate.of(2024, 1, 1),
            to = LocalDate.of(2024, 1, 31),
            assignment = anAssignment().toDomain().toWorkDayAssignment(),
            status = ApprovalStatus.REQUESTED,
            sheets =
                listOf(
                    WorkDaySheet("some-sheet", UUID.fromString("51b23e2e-bb80-45d3-aac5-f764aa7b2fc3")),
                ),
        )

    @Test
    fun `Send email`() {
        val workDay = aWorkday

        val expectedEmailMessage =
            """
            <p>Your workday at DHL has been updated.<p>
            <div>
                <p>Workday state</p>
                <ul>
                    <li>Client: DHL</li>
                    <li>Role: -</li>
                    <li>Project: -</li>
                    <li>From: 01-01-2024</li>
                    <li>Up to and including: 31-01-2024</li>
                    <li>Total worked hours: 40.0</li>
                    <li>Status: REQUESTED</li>
                </ul>
            </div>
            """.trimIndent()
        val templateVariables = mapOf("email_message" to "the template variables")
        every {
            emailService.createTemplateVariables(
                workDay.assignment.person.firstname,
                expectedEmailMessage,
            )
        }.returns(templateVariables)

        val templateId = 3
        every { mailjetTemplateProperties.updateTemplateId }.returns(templateId)

        service.sendUpdate(workDay)

        verify {
            emailService.sendEmailMessage(
                workDay.assignment.person.receiveEmail,
                workDay.assignment.person.email,
                "Workday update: 01-01-2024 to 31-01-2024 at DHL",
                templateVariables,
                templateId,
            )
        }
    }

    @Test
    fun `Send notification`() {
        val workDay = aWorkday
        val expectedEmailMessage =
            """
            <p>There is an update from Henk regarding the hours worked in January.</p>
            <div>
                <p>Workday state</p>
                <ul>
                    <li>Client: DHL</li>
                    <li>Role: -</li>
                    <li>Project: -</li>
                    <li>From: 01-01-2024</li>
                    <li>Up to and including: 31-01-2024</li>
                    <li>Total worked hours: 40.0</li>
                    <li>Status: REQUESTED</li>
                </ul>
            </div>
            """.trimIndent()
        val templateVariables = mapOf("email_message" to "the template variables")
        every {
            emailService.createTemplateVariables(
                workDay.assignment.person.firstname,
                expectedEmailMessage,
            )
        }.returns(templateVariables)

        val templateId = 3
        every { mailjetTemplateProperties.notificationTemplateId }.returns(templateId)

        service.sendNotification(workDay)

        verify {
            emailService.sendEmailNotification(
                "Workday update for Henk (DHL) in January",
                templateVariables,
                templateId,
            )
        }
    }
}
