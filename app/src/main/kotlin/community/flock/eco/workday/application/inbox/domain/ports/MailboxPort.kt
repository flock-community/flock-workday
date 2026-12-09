package community.flock.eco.workday.application.inbox.domain.ports

import community.flock.eco.workday.application.inbox.domain.model.IncomingEmail
import community.flock.eco.workday.application.inbox.domain.model.MessageId

interface MailboxPort<ID : MessageId> {
    fun listMessageIds(): List<ID>

    fun fetch(messageId: ID): IncomingEmail

    fun label(
        messageId: ID,
        label: String,
    )
}
