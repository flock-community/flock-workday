package community.flock.eco.workday.application.inbox.adapters.outbound.google

import community.flock.eco.workday.application.inbox.domain.model.MessageId

@JvmInline
value class GmailMessageId(
    override val value: String,
) : MessageId {
    init {
        require(value.isNotBlank() && value.length <= 255 && value.none { it.isWhitespace() }) {
            "Invalid Gmail message id"
        }
    }
}
