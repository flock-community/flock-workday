package community.flock.eco.workday.application.aigentic.domain.model

import java.time.Instant

data class IncomingEmail(
    val messageId: MessageId,
    val threadId: String,
    val from: String,
    val to: List<String>,
    val subject: String,
    val receivedAt: Instant,
    val body: String,
    val attachmentNames: List<String>,
)
