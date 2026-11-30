package community.flock.eco.workday.application.email

interface MailService {
    fun sendMail(message: MailMessage)
}
