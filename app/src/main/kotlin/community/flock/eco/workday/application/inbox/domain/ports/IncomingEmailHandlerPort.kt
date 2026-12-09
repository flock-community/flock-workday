package community.flock.eco.workday.application.inbox.domain.ports

import community.flock.eco.workday.application.inbox.domain.model.EmailCategory
import community.flock.eco.workday.application.inbox.domain.model.IncomingEmail

fun interface IncomingEmailHandlerPort {
    fun handle(
        email: IncomingEmail,
        category: EmailCategory,
    )
}
