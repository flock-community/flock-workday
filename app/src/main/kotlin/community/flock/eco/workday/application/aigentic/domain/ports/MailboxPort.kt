package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail
import community.flock.eco.workday.application.aigentic.domain.model.MessageId

interface MailboxPort<ID : MessageId> {
    fun listMessageIds(): List<ID>

    fun fetch(messageId: ID): IncomingEmail

    fun label(
        messageId: ID,
        label: String,
    )
}
