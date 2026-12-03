package community.flock.eco.workday.application.email.domain.services

import community.flock.eco.workday.application.email.domain.model.ReminderRecipient
import community.flock.eco.workday.application.email.domain.ports.PersonPort
import community.flock.eco.workday.application.email.domain.ports.WorkDayHoursPort
import java.math.BigDecimal
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class WorkDayReminderService(
    private val workDayHoursPort: WorkDayHoursPort,
    private val personPort: PersonPort,
    private val emailService: EmailService,
    private val reminderTemplateId: Int,
) {
    /** Reminds everyone who wants reminders and has no work day hours in the previous month; [locale] names the month. */
    fun sendReminders(locale: Locale) {
        val yearMonth = YearMonth.now().minusMonths(1)
        val from = yearMonth.atDay(1)
        val to = yearMonth.atEndOfMonth()
        workDayHoursPort
            .findWorkDayHoursPerPerson(from, to)
            // equals, not compareTo: a total of zero with another scale, such as 0.0, does not count as
            // no hours. Kept as it was.
            .filter { it.workDayHours == BigDecimal.ZERO }
            .mapNotNull { personPort.findRecipient(it.personUuid) }
            .filter { it.reminders }
            .forEach { sendReminder(it, locale) }
    }

    fun sendReminder(
        recipient: ReminderRecipient,
        locale: Locale,
    ) {
        val previousMonth = YearMonth.now().minusMonths(1)
        val monthString = previousMonth.month.getDisplayName(TextStyle.FULL, locale)

        val subject = "Please submit your hours for $monthString."
        val emailMessage =
            "We didn't receive your hours for $monthString.\n" +
                "Please submit your hours in the Workday App."
        val templateVariables = emailService.createTemplateVariables(recipient.firstname, emailMessage)

        emailService.sendEmailMessage(
            recipient.receiveEmail,
            recipient.email,
            subject,
            templateVariables,
            reminderTemplateId,
        )
    }
}
