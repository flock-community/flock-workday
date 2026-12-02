package community.flock.eco.workday.application.email.domain.ports

import community.flock.eco.workday.application.email.domain.model.EmailMessage

interface EmailSendPort {
    /** Sends [message]; a failure of the mail provider is not passed on to the caller. */
    fun send(message: EmailMessage)
}
