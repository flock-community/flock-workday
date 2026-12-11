package community.flock.eco.workday.application.aigentic.adapters.outbound.google

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.gmail.Gmail
import com.google.api.services.gmail.GmailScopes
import com.google.api.services.gmail.model.Label
import com.google.api.services.gmail.model.MessagePart
import com.google.api.services.gmail.model.ModifyMessageRequest
import com.google.auth.http.HttpCredentialsAdapter
import com.google.auth.oauth2.ServiceAccountCredentials
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail
import community.flock.eco.workday.application.aigentic.domain.ports.MailboxPort
import community.flock.eco.workday.application.config.properties.InboxProperties
import jakarta.mail.internet.InternetAddress
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

class GmailMailboxAdapter(
    private val properties: InboxProperties,
) : MailboxPort<GmailMessageId> {
    private val gmail by lazy { gmailClient() }
    private val labelIds = ConcurrentHashMap<String, String>()

    override fun listMessageIds(): List<GmailMessageId> =
        gmail
            .users()
            .messages()
            .list(properties.mailbox)
            .setQ(properties.query)
            .setMaxResults(properties.maxMessages)
            .execute()
            .messages
            .orEmpty()
            .map { GmailMessageId(it.id) }

    override fun fetch(messageId: GmailMessageId): IncomingEmail {
        val message =
            gmail
                .users()
                .messages()
                .get(properties.mailbox, messageId.value)
                .setFormat("full")
                .execute()
        val parts = message.payload.flatten()
        val headers =
            message.payload.headers
                .orEmpty()
                .associate { it.name.lowercase() to it.value }
        return IncomingEmail(
            messageId = GmailMessageId(message.id),
            threadId = message.threadId,
            from = headers["from"].orEmpty(),
            to = headers["to"]?.let { InternetAddress.parseHeader(it, false).map(InternetAddress::toString) }.orEmpty(),
            subject = headers["subject"].orEmpty(),
            receivedAt = Instant.ofEpochMilli(message.internalDate),
            body = parts.textBody(),
            attachmentNames = parts.mapNotNull { part -> part.filename?.takeIf { it.isNotBlank() } },
        )
    }

    override fun label(
        messageId: GmailMessageId,
        label: String,
    ) {
        gmail
            .users()
            .messages()
            .modify(properties.mailbox, messageId.value, ModifyMessageRequest().setAddLabelIds(listOf(labelId(label))))
            .execute()
    }

    private fun labelId(name: String): String = labelIds.getOrPut(name) { existingLabelId(name) ?: createLabel(name) }

    private fun existingLabelId(name: String): String? =
        gmail
            .users()
            .labels()
            .list(properties.mailbox)
            .execute()
            .labels
            .orEmpty()
            .firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?.id

    private fun createLabel(name: String): String =
        gmail
            .users()
            .labels()
            .create(
                properties.mailbox,
                Label().setName(name).setLabelListVisibility("labelShow").setMessageListVisibility("show"),
            ).execute()
            .id

    private fun MessagePart.flatten(): List<MessagePart> = listOf(this) + parts.orEmpty().flatMap { it.flatten() }

    private fun List<MessagePart>.textBody(): String =
        inlinePart("text/plain")?.decodedText()
            ?: inlinePart("text/html")?.decodedText()?.stripHtml()
            ?: ""

    private fun List<MessagePart>.inlinePart(mimeType: String): MessagePart? =
        firstOrNull { it.mimeType == mimeType && it.filename.isNullOrBlank() && it.body?.data != null }

    private fun MessagePart.decodedText(): String = String(body.decodeData(), Charsets.UTF_8)

    private fun String.stripHtml(): String =
        replace(Regex("(?is)<(script|style)[^>]*>.*?</\\1>"), " ")
            .replace(Regex("<[^>]+>"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun gmailClient(): Gmail {
        check(properties.serviceAccountKey.isNotBlank()) { "flock.eco.workday.inbox.service-account-key is not set" }
        val credentials =
            ServiceAccountCredentials
                .fromStream(properties.serviceAccountKey.byteInputStream())
                .createScoped(GmailScopes.GMAIL_MODIFY)
                .createDelegated(properties.mailbox)
        return Gmail
            .Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                HttpCredentialsAdapter(credentials),
            ).setApplicationName("flock-workday")
            .build()
    }
}
