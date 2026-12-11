package community.flock.eco.workday.application.email.adapters.outbound.mailjet

import com.mailjet.client.MailjetClient
import com.mailjet.client.MailjetRequest
import community.flock.eco.workday.application.config.properties.MailjetTemplateProperties
import community.flock.eco.workday.application.config.properties.NotificationProperties
import community.flock.eco.workday.application.email.domain.model.EmailMessage
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import io.mockk.every
import io.mockk.slot
import io.mockk.spyk
import org.json.JSONObject
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.fail
import java.time.YearMonth
import kotlin.test.assertEquals

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
internal class MailjetServiceTest {
    private lateinit var service: MailjetService
    private lateinit var client: MailjetClient
    private lateinit var notificationProperties: NotificationProperties
    private lateinit var mailjetTemplateProperties: MailjetTemplateProperties

    private val person =
        Person(
            firstname = "First",
            lastname = "Last",
            email = "person@test.com",
            position = "",
            number = "",
            userId = null,
        ).toDomain(user = null)

    @BeforeAll
    fun beforeAll() {
        mailjetTemplateProperties =
            MailjetTemplateProperties(reminderTemplateId = 2, updateTemplateId = 3, notificationTemplateId = 4)

        notificationProperties = NotificationProperties("recipient@test.com")

        client = spyk(DummyMailjetClient())

        service = MailjetService(notificationProperties, mailjetTemplateProperties, client)
    }

    @Test
    fun sendEmailMessage_shouldCreateAMailjetRequest() {
        val requestSlot = slot<MailjetRequest>()
        every { client.post(capture(requestSlot)) } returns null

        service.send(
            EmailMessage(
                recipientEmail = "some.mail@adress.com",
                recipientName = "recipient",
                subject = "Nice subjectline",
                templateVariables = mapOf("key01" to "value01"),
                templateId = mailjetTemplateProperties.updateTemplateId,
            ),
        )

        val recipientEmail = requestSlot.captured.getSingleRecipientEmail()
        assertEquals(recipientEmail, "some.mail@adress.com")
        val subjectLine = requestSlot.captured.getSubjectLine()
        assertEquals(subjectLine, "Nice subjectline")
        val templateId = requestSlot.captured.getSingleTemplateId()
        assertEquals(templateId, mailjetTemplateProperties.updateTemplateId)
        // The variables of the domain mail reach Mailjet as a JSON object
        assertEquals(
            "value01",
            requestSlot.captured
                .getSingleMessage()
                .getJSONObject("Variables")
                .getString("key01"),
        )
        assertEquals(
            "recipient",
            requestSlot.captured
                .getSingleMessage()
                .getSingleRecipient()
                .getString("Name"),
        )
    }

    @Test
    fun sendUpdate_sendToGlobalRecipient() {
        val requestSlot = slot<MailjetRequest>()
        every { client.post(capture(requestSlot)) } returns null

        service.sendUpdate(person, YearMonth.now())

        val email = requestSlot.captured.getSingleRecipientEmail()
        assertEquals(notificationProperties.recipient, email)
    }

    @Test
    fun sendReminder_sendToContextPerson() {
        val requestSlot = slot<MailjetRequest>()
        every { client.post(capture(requestSlot)) } returns null

        service.sendReminder(person, YearMonth.now())

        val email = requestSlot.captured.getSingleRecipientEmail()
        assertEquals(person.email, email)
    }

    @Test
    fun sendUpdate_useUpdateTemplate() {
        val requestSlot = slot<MailjetRequest>()
        every { client.post(capture(requestSlot)) } returns null

        service.sendUpdate(person, YearMonth.now())

        val templateId = requestSlot.captured.getSingleTemplateId()
        assertEquals(mailjetTemplateProperties.updateTemplateId, templateId)
    }

    @Test
    fun sendReminder_useReminderTemplate() {
        val requestSlot = slot<MailjetRequest>()
        every { client.post(capture(requestSlot)) } returns null

        service.sendReminder(person, YearMonth.now())

        val templateId = requestSlot.captured.getSingleTemplateId()

        assertEquals(mailjetTemplateProperties.reminderTemplateId, templateId)
    }

    private fun MailjetRequest.getSingleTemplateId() =
        getSingleMessage()
            .optInt("TemplateID", -1)

    private fun MailjetRequest.getSingleRecipientEmail() = getSingleMessage().getSingleRecipient().getEmail()

    private fun MailjetRequest.getSubjectLine() = getSingleMessage().getSubject()

    private fun MailjetRequest.getSingleMessage() =
        bodyJSON
            .apply {
                println(this.toString(2))
            }.getJSONArray("Messages")
            .apply { assertEquals(1, length(), "Found more than one message") }
            .getJSONObject(0)

    private fun JSONObject.getSingleRecipient() =
        getJSONArray("To")
            .apply { assertEquals(1, length(), "Found more than one recipient") }
            .getJSONObject(0)

    private fun JSONObject.getEmail() =
        optString("Email")
            ?: fail("No email property found")

    private fun JSONObject.getSubject() =
        optString("Subject")
            ?: fail("No subject property found")
}
