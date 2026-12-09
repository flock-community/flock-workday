package community.flock.eco.workday.application.inbox.adapters.outbound.logging

import community.flock.eco.workday.application.inbox.domain.model.EmailCategory
import community.flock.eco.workday.application.inbox.domain.model.IncomingEmail
import community.flock.eco.workday.application.inbox.domain.ports.IncomingEmailHandlerPort
import org.slf4j.LoggerFactory

class LoggingIncomingEmailHandler : IncomingEmailHandlerPort {
    private val logger = LoggerFactory.getLogger(javaClass)

    override fun handle(
        email: IncomingEmail,
        category: EmailCategory,
    ) {
        logger.info(
            "Incoming email {} received at {} with {} attachment(s) classified as {}",
            email.messageId,
            email.receivedAt,
            email.attachmentNames.size,
            category,
        )
    }
}
