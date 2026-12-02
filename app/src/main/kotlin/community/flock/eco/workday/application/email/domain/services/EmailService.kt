package community.flock.eco.workday.application.email.domain.services

import community.flock.eco.workday.application.email.domain.model.EmailMessage
import community.flock.eco.workday.application.email.domain.ports.EmailSendPort

class EmailService(
    private val emailSendPort: EmailSendPort,
    private val notificationRecipient: String,
) {
    /** Sends the mail, unless the person chose not to receive mail. */
    fun sendEmailMessage(
        personReceiveEmail: Boolean,
        recipientEmail: String,
        emailSubject: String,
        templateVariables: Map<String, String>,
        templateId: Int,
    ) {
        if (personReceiveEmail) {
            emailSendPort.send(
                EmailMessage(
                    recipientEmail = recipientEmail,
                    // Every mail is addressed to the name "recipient", not to the name of the person
                    recipientName = "recipient",
                    subject = emailSubject,
                    templateVariables = templateVariables,
                    templateId = templateId,
                ),
            )
        }
    }

    /** Sends the mail to the address that receives the notifications of the application. */
    fun sendEmailNotification(
        emailSubject: String,
        templateVariables: Map<String, String>,
        templateId: Int,
    ) {
        sendEmailMessage(
            true,
            notificationRecipient,
            emailSubject,
            templateVariables,
            templateId,
        )
    }

    fun createTemplateVariables(
        salutation: String,
        emailMessage: String,
        url: String = "https://workday.flock.community",
    ): Map<String, String> =
        mapOf(
            "recipient_salutation" to salutation,
            "email_message" to emailMessage,
            "workday_url" to url,
        )
}
