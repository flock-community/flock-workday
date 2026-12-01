package community.flock.eco.workday.application.email.service

import community.flock.eco.workday.application.email.model.MailMessage

interface MailService {
    fun sendMail(message: MailMessage)
}
