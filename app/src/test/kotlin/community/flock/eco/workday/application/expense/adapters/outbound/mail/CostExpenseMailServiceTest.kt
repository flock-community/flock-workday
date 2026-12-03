package community.flock.eco.workday.application.expense.adapters.outbound.mail

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.config.properties.MailjetTemplateProperties
import community.flock.eco.workday.application.email.domain.services.EmailService
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.CostExpense
import community.flock.eco.workday.application.expense.adapters.outbound.person.toExpensePerson
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.adapters.outbound.database.model.aPerson
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.UUID

class CostExpenseMailServiceTest {
    private val emailService: EmailService = mockk(relaxed = true)
    private val mailjetTemplateProperties: MailjetTemplateProperties = mockk()

    private val service = CostExpenseMailService(emailService, mailjetTemplateProperties)

    @Test
    fun `Send email`() {
        val costExpense =
            community.flock.eco.workday.application.expense.domain.model.CostExpense(
                id = UUID.randomUUID(),
                date = LocalDate.of(2025, 2, 13),
                description = "Aankoop ergonomische hagelslag",
                person = aPerson().toDomain().toExpensePerson(),
                status = ApprovalStatus.REQUESTED,
                amount = 43.21,
                files = mutableListOf(),
            )

        val expectedEmailMessage =
            """
            <p>Your cost expense for 'Aankoop ergonomische hagelslag' has been updated.<p>
            <div>
                <p>Cost expense state:</p>
                <ul>
                    <li>Description: Aankoop ergonomische hagelslag</li>
                    <li>Incurred on: 13-02-2025</li>
                    <li>Amount: €43.21</li>
                    <li>Status: REQUESTED</li>
                </ul>
            </div>
            """.trimIndent()
        val templateVariables = mapOf("email_message" to "the template variables")
        every {
            emailService.createTemplateVariables(
                costExpense.person.firstname,
                expectedEmailMessage,
            )
        }.returns(templateVariables)

        val templateId = 3
        every { mailjetTemplateProperties.updateTemplateId }.returns(templateId)

        service.sendUpdate(costExpense)

        verify {
            emailService.sendEmailMessage(
                costExpense.person.receiveEmail,
                costExpense.person.email,
                "Cost expense update: Aankoop ergonomische hagelslag",
                templateVariables,
                templateId,
            )
        }
    }
}
