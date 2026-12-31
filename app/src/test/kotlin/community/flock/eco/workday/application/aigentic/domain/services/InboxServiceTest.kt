package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.EmailCategory
import community.flock.eco.workday.application.aigentic.domain.model.EmailJob
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail
import community.flock.eco.workday.application.aigentic.domain.model.MessageId
import community.flock.eco.workday.application.aigentic.domain.ports.EmailClassifierPort
import community.flock.eco.workday.application.aigentic.domain.ports.MailboxPort
import community.flock.eco.workday.application.aigentic.domain.ports.ProcessedEmailPersistencePort
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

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

    private val other = EmailClassifierPort { _, _ -> EmailCategory.OTHER }

    private val createdJobs = mutableListOf<String>()
    private val extractedRuns = mutableListOf<AgentTrace>()

    private fun jobs(read: (IncomingEmail) -> EmailJob?) =
        JobFromEmailService(
            extractor = { email, _, _, trace -> read(email).also { extractedRuns += trace } },
            jobs = { job -> "job-${job.title}".also { createdJobs += it } },
            clients = { emptyList() },
            webSources = WebSourceService(browserService()),
        )

    private val noJobs = jobs { null }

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
                noJobs,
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
                noJobs,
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
                noJobs,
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
        val failingClassifier =
            EmailClassifierPort { email, _ ->
                if (email.messageId.value ==
                    "b"
                ) {
                    error("aigentic down")
                } else {
                    EmailCategory.OTHER
                }
            }
        val failing = InboxService(mailbox, processedEmails, failingClassifier, { _, _ -> }, noJobs, clock)

        assertThrows<IllegalStateException> { failing.sync() }
        assertEquals(setOf("a"), processedEmails.processed)

        val handled = mutableListOf<String>()
        val retrying = InboxService(mailbox, processedEmails, other, { email, _ -> handled += email.messageId.value }, noJobs, clock)
        assertEquals(1, retrying.sync())
        assertEquals(listOf("b"), handled)
    }

    @Test
    fun `labels emails by category and leaves other emails unlabelled`() {
        val mailbox = FakeMailbox(listOf("e", "d", "c", "b", "a"))
        val classifier =
            EmailClassifierPort { email, _ ->
                when (email.messageId.value) {
                    "a" -> EmailCategory.JOB
                    "b" -> EmailCategory.RECRUITMENT
                    "c" -> EmailCategory.HOURS
                    "d" -> EmailCategory.CONTRACTS
                    else -> EmailCategory.OTHER
                }
            }

        InboxService(mailbox, FakeProcessedEmails(), classifier, { _, _ -> }, noJobs, clock).sync()

        assertEquals(
            mapOf("a" to "Job", "b" to "Recruitment", "c" to "Hours", "d" to "Contracts"),
            mailbox.labels,
        )
    }

    @Test
    fun `hands each email to the handler with its category`() {
        val handled = mutableListOf<Pair<String, EmailCategory>>()
        val classifier =
            EmailClassifierPort { email, _ -> if (email.messageId.value == "a") EmailCategory.JOB else EmailCategory.RECRUITMENT }
        val service =
            InboxService(FakeMailbox(listOf("b", "a")), FakeProcessedEmails(), classifier, { email, category ->
                handled += email.messageId.value to category
            }, noJobs, clock)

        service.sync()

        assertEquals(listOf("a" to EmailCategory.JOB, "b" to EmailCategory.RECRUITMENT), handled)
    }

    @Test
    fun `creates a job for a job email and not for other email`() {
        val classifier = EmailClassifierPort { email, _ -> if (email.messageId.value == "a") EmailCategory.JOB else EmailCategory.HOURS }
        val read = mutableListOf<String>()
        val jobEmails =
            jobs { email ->
                read += email.messageId.value
                EmailJob(email.subject, "", null, null, null, null, null)
            }

        InboxService(FakeMailbox(listOf("b", "a")), FakeProcessedEmails(), classifier, { _, _ -> }, jobEmails, clock).sync()

        assertEquals(listOf("a"), read)
        assertEquals(listOf("job-Subject a"), createdJobs)
    }

    @Test
    fun `the classifier and the assignment agent of an email run under the sync of that email`() {
        val classified = mutableListOf<AgentTrace>()
        val classifier =
            EmailClassifierPort { _, trace ->
                classified += trace
                EmailCategory.JOB
            }

        InboxService(FakeMailbox(listOf("a")), FakeProcessedEmails(), classifier, { _, _ -> }, jobs { null }, clock).sync()

        val classification = classified.single()
        val assignment = extractedRuns.single()
        assertEquals("email:a", classification.traceId)
        assertEquals(AgentTrace.INBOX_CLASSIFIER, classification.agent)
        assertEquals(AgentTrace.INBOX_SYNC, classification.parentAgent)
        assertEquals("email:a", assignment.traceId)
        assertEquals(AgentTrace.ASSIGNMENT_AGENT, assignment.agent)
        assertEquals(classification.parentRunId, assignment.parentRunId)
        assertNotEquals(classification.runId, assignment.runId)
    }

    @Test
    fun `a job email whose job cannot be created is labelled but not marked processed`() {
        val processedEmails = FakeProcessedEmails()
        val mailbox = FakeMailbox(listOf("a"))
        val failing = jobs { error("gemini down") }

        assertThrows<IllegalStateException> {
            InboxService(mailbox, processedEmails, { _, _ -> EmailCategory.JOB }, { _, _ -> }, failing, clock).sync()
        }

        assertEquals(mapOf("a" to "Job"), mailbox.labels)
        assertEquals(emptySet(), processedEmails.processed)
    }
}
