package community.flock.eco.workday.application.email.domain.services

import community.flock.eco.workday.application.email.domain.model.EmailMessage
import community.flock.eco.workday.application.email.domain.model.PersonWorkDayHours
import community.flock.eco.workday.application.email.domain.model.ReminderRecipient
import community.flock.eco.workday.application.email.domain.ports.EmailSendPort
import community.flock.eco.workday.application.email.domain.ports.PersonPort
import community.flock.eco.workday.application.email.domain.ports.WorkDayHoursPort
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.adapters.outbound.database.model.aPerson
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID
import kotlin.test.assertEquals

class WorkDayReminderServiceTest {
    private val sent = mutableListOf<EmailMessage>()
    private val emailSendPort =
        object : EmailSendPort {
            override fun send(message: EmailMessage) {
                sent.add(message)
            }
        }
    private val personPort: PersonPort = mockk()

    private fun person(
        email: String,
        reminders: Boolean = true,
        receiveEmail: Boolean = true,
    ) = aPerson()
        .toDomain()
        .copy(uuid = UUID.randomUUID(), email = email, reminders = reminders, receiveEmail = receiveEmail)
        .also {
            every {
                personPort.findRecipient(
                    it.uuid,
                )
            } returns ReminderRecipient(it.firstname, it.email, it.reminders, it.receiveEmail)
        }

    @Test
    fun `reminds who has no hours in the previous month and wants reminders`() {
        val withoutHours = person("without@test.com")
        val withHours = person("with@test.com")
        val zeroWithScale = person("scale@test.com")
        val noReminders = person("noreminders@test.com", reminders = false)
        val noEmail = person("noemail@test.com", receiveEmail = false)
        val unknown = UUID.randomUUID().also { every { personPort.findRecipient(it) } returns null }

        val previousMonth = YearMonth.now().minusMonths(1)
        val periods = mutableListOf<Pair<LocalDate, LocalDate>>()
        val workDayHoursPort =
            object : WorkDayHoursPort {
                override fun findWorkDayHoursPerPerson(
                    from: LocalDate,
                    to: LocalDate,
                ): List<PersonWorkDayHours> {
                    periods.add(from to to)
                    return listOf(
                        PersonWorkDayHours(withoutHours.uuid, BigDecimal.ZERO),
                        PersonWorkDayHours(withHours.uuid, BigDecimal("8")),
                        PersonWorkDayHours(zeroWithScale.uuid, BigDecimal("0.0")),
                        PersonWorkDayHours(noReminders.uuid, BigDecimal.ZERO),
                        PersonWorkDayHours(noEmail.uuid, BigDecimal.ZERO),
                        PersonWorkDayHours(unknown, BigDecimal.ZERO),
                    )
                }
            }
        val service =
            WorkDayReminderService(
                workDayHoursPort = workDayHoursPort,
                personPort = personPort,
                emailService = EmailService(emailSendPort, "notifications@test.com"),
                reminderTemplateId = 2,
            )

        service.sendReminders(Locale.ENGLISH)

        val month = previousMonth.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        assertEquals(listOf(previousMonth.atDay(1) to previousMonth.atEndOfMonth()), periods)
        assertEquals(
            listOf(
                EmailMessage(
                    recipientEmail = "without@test.com",
                    recipientName = "recipient",
                    subject = "Please submit your hours for $month.",
                    templateVariables =
                        mapOf(
                            "recipient_salutation" to withoutHours.firstname,
                            "email_message" to
                                "We didn't receive your hours for $month.\nPlease submit your hours in the Workday App.",
                            "workday_url" to "https://workday.flock.community",
                        ),
                    templateId = 2,
                ),
            ),
            sent,
        )
    }
}
