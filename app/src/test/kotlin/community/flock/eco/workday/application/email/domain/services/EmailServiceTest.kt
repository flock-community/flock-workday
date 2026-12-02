package community.flock.eco.workday.application.email.domain.services

import community.flock.eco.workday.application.email.domain.model.EmailMessage
import community.flock.eco.workday.application.email.domain.ports.EmailSendPort
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class EmailServiceTest {
    private val sent = mutableListOf<EmailMessage>()
    private val emailSendPort =
        object : EmailSendPort {
            override fun send(message: EmailMessage) {
                sent.add(message)
            }
        }

    private val service = EmailService(emailSendPort, "notifications@test.com")

    @Test
    fun `a mail is sent to someone who receives mail`() {
        service.sendEmailMessage(true, "person@test.com", "Subject", mapOf("key" to "value"), 3)

        assertEquals(
            listOf(EmailMessage("person@test.com", "recipient", "Subject", mapOf("key" to "value"), 3)),
            sent,
        )
    }

    @Test
    fun `no mail is sent to someone who does not receive mail`() {
        service.sendEmailMessage(false, "person@test.com", "Subject", mapOf("key" to "value"), 3)

        assertEquals(emptyList(), sent)
    }

    @Test
    fun `a notification goes to the notification address`() {
        service.sendEmailNotification("Subject", mapOf("key" to "value"), 4)

        assertEquals(
            listOf(EmailMessage("notifications@test.com", "recipient", "Subject", mapOf("key" to "value"), 4)),
            sent,
        )
    }

    @Test
    fun `the template variables hold the salutation, the message and the url`() {
        assertEquals(
            mapOf(
                "recipient_salutation" to "Henk",
                "email_message" to "Hello",
                "workday_url" to "https://workday.flock.community",
            ),
            service.createTemplateVariables("Henk", "Hello"),
        )
    }
}
