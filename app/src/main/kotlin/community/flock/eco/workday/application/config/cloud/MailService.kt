package community.flock.eco.workday.application.config.cloud

// Plain text mail of the cloud stub. Nothing in the application sends one: the mails go through the
// EmailSendPort of the email slice.
interface MailService {
    fun sendMail(message: MailMessage)
}
