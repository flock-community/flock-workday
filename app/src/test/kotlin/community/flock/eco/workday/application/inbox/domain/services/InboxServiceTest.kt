package community.flock.eco.workday.application.inbox.domain.services

import community.flock.eco.workday.application.inbox.domain.model.EmailCategory
import community.flock.eco.workday.application.inbox.domain.model.IncomingEmail
import community.flock.eco.workday.application.inbox.domain.model.MessageId
import community.flock.eco.workday.application.inbox.domain.ports.EmailClassifierPort
import community.flock.eco.workday.application.inbox.domain.ports.MailboxPort
import community.flock.eco.workday.application.inbox.domain.ports.ProcessedEmailPersistencePort
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals

class InboxServiceTest {
    private data class TestId(
        override val value: String,
    ) : MessageId

    private class FakeMailbox(
        private val newestFirst: List<String>,
    ) : MailboxPort<TestId> {
        val labels = mutableMapOf<String, String>()

        override fun listMessageIds() = newestFirst.map(::TestId)

        override fun label(
            messageId: TestId,
            label: String,
        ) {
            labels[messageId.value] = label
        }

        override fun fetch(messageId: TestId) =
            IncomingEmail(
                messageId = messageId,
                threadId = "thread-${messageId.value}",
                from = "someone@example.com",
                to = listOf("inbox@example.com"),
                subject = "Subject ${messageId.value}",
                receivedAt = Instant.EPOCH,
                body = "Body",
                attachmentNames = emptyList(),
            )
    }

    private class FakeProcessedEmails(
        initial: Set<String> = emptySet(),
    ) : ProcessedEmailPersistencePort {
        val processed = initial.toMutableSet()

        override fun <ID : MessageId> findProcessedIds(messageIds: Collection<ID>): Set<ID> =
            messageIds.filter { it.value in processed }.toSet()

        override fun markProcessed(
            messageId: MessageId,
            processedAt: Instant,
        ) {
            processed += messageId.value
        }
    }

    private val clock = Clock.fixed(Instant.parse("2026-12-02T09:00:00Z"), ZoneOffset.UTC)

    private val other = EmailClassifierPort { EmailCategory.OTHER }

    @Test
    fun `handles new emails oldest first and marks them processed`() {
        val handled = mutableListOf<String>()
        val processedEmails = FakeProcessedEmails()
        val service =
            InboxService(
                FakeMailbox(listOf("c", "b", "a")),
                processedEmails,
                other,
                { email, _ -> handled += email.messageId.value },
                clock,
            )

        val count = service.sync()

        assertEquals(3, count)
        assertEquals(listOf("a", "b", "c"), handled)
        assertEquals(setOf("a", "b", "c"), processedEmails.processed)
    }

    @Test
    fun `skips emails that were processed before`() {
        val handled = mutableListOf<String>()
        val service =
            InboxService(
                FakeMailbox(listOf("c", "b", "a")),
                FakeProcessedEmails(setOf("a", "c")),
                other,
                { email, _ -> handled += email.messageId.value },
                clock,
            )

        assertEquals(1, service.sync())
        assertEquals(listOf("b"), handled)
    }

    @Test
    fun `a second sync handles nothing`() {
        val handled = mutableListOf<String>()
        val service =
            InboxService(
                FakeMailbox(listOf("b", "a")),
                FakeProcessedEmails(),
                other,
                { email, _ -> handled += email.messageId.value },
                clock,
            )

        service.sync()
        assertEquals(0, service.sync())
        assertEquals(listOf("a", "b"), handled)
    }

    @Test
    fun `an email whose classification fails is not marked processed and is retried`() {
        val processedEmails = FakeProcessedEmails()
        val mailbox = FakeMailbox(listOf("b", "a"))
        val failingClassifier = EmailClassifierPort { if (it.messageId.value == "b") error("aigentic down") else EmailCategory.OTHER }
        val failing = InboxService(mailbox, processedEmails, failingClassifier, { _, _ -> }, clock)

        assertThrows<IllegalStateException> { failing.sync() }
        assertEquals(setOf("a"), processedEmails.processed)

        val handled = mutableListOf<String>()
        val retrying = InboxService(mailbox, processedEmails, other, { email, _ -> handled += email.messageId.value }, clock)
        assertEquals(1, retrying.sync())
        assertEquals(listOf("b"), handled)
    }

    @Test
    fun `labels emails by category and leaves other emails unlabelled`() {
        val mailbox = FakeMailbox(listOf("e", "d", "c", "b", "a"))
        val classifier =
            EmailClassifierPort {
                when (it.messageId.value) {
                    "a" -> EmailCategory.ASSIGNMENT
                    "b" -> EmailCategory.RECRUITMENT
                    "c" -> EmailCategory.HOURS
                    "d" -> EmailCategory.CONTRACTS
                    else -> EmailCategory.OTHER
                }
            }

        InboxService(mailbox, FakeProcessedEmails(), classifier, { _, _ -> }, clock).sync()

        assertEquals(
            mapOf("a" to "Assignment", "b" to "Recruitment", "c" to "Hours", "d" to "Contracts"),
            mailbox.labels,
        )
    }

    @Test
    fun `hands each email to the handler with its category`() {
        val handled = mutableListOf<Pair<String, EmailCategory>>()
        val classifier =
            EmailClassifierPort { if (it.messageId.value == "a") EmailCategory.ASSIGNMENT else EmailCategory.RECRUITMENT }
        val service =
            InboxService(FakeMailbox(listOf("b", "a")), FakeProcessedEmails(), classifier, { email, category ->
                handled += email.messageId.value to category
            }, clock)

        service.sync()

        assertEquals(listOf("a" to EmailCategory.ASSIGNMENT, "b" to EmailCategory.RECRUITMENT), handled)
    }
}
