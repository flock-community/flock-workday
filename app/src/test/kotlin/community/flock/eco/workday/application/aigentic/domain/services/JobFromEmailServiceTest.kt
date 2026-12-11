package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AigenticClient
import community.flock.eco.workday.application.aigentic.domain.model.EmailJob
import community.flock.eco.workday.application.aigentic.domain.model.IncomingEmail
import community.flock.eco.workday.application.aigentic.domain.model.MessageId
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JobFromEmailServiceTest {
    private data class TestId(
        override val value: String,
    ) : MessageId

    private val email =
        IncomingEmail(
            messageId = TestId("a"),
            threadId = "thread-a",
            from = "fm.inleen@stedin.net",
            to = listOf("inbox@flock.community"),
            subject = "Nieuwe aanvraag SRQ177960 Support Analist",
            receivedAt = Instant.EPOCH,
            body = "Hierbij de link naar de aanvraag: https://stedin-vms.my.site.com/vms/a1JQt00000Ft3uHMAR",
            attachmentNames = emptyList(),
        )

    private val stedin = AigenticClient(code = "stedin", name = "Stedin")
    private val created = mutableListOf<EmailJob>()
    private val webSources =
        WebSourceService({ "" }, StedinRequestService({ _, _ -> null }, { _, _ -> "" }, { _, _ -> error("no Stedin") }))

    private fun service(job: EmailJob?) =
        JobFromEmailService(
            extractor = { _, _, _ -> job },
            jobs = { "code".also { _ -> created += it } },
            clients = { listOf(stedin) },
            webSources = webSources,
        )

    private val job =
        EmailJob(
            title = " Support Analist ",
            description = " Support voor de IT ",
            startDate = LocalDate.parse("2027-01-04"),
            endDate = LocalDate.parse("2027-06-30"),
            rate = 95.0,
            clientCode = "stedin",
        )

    @Test
    fun `creates the job the agent read`() {
        assertEquals("code", service(job).createJob(email))
        assertEquals(listOf(job.copy(title = "Support Analist", description = "Support voor de IT")), created)
    }

    @Test
    fun `creates no job when the email asks for no work`() {
        assertNull(service(null).createJob(email))
        assertEquals(emptyList(), created)
    }

    @Test
    fun `leaves out what the job slice would refuse, instead of failing the email`() {
        service(job.copy(title = " ", endDate = LocalDate.parse("2026-12-01"), rate = -1.0, clientCode = "eneco")).createJob(email)

        val stored = created.single()
        assertEquals("Nieuwe aanvraag SRQ177960 Support Analist", stored.title)
        assertNull(stored.endDate)
        assertNull(stored.rate)
        assertNull(stored.clientCode)
        assertEquals(job.startDate, stored.startDate)
    }

    @Test
    fun `gives the agent the known clients and a link reader`() {
        var clients: List<AigenticClient>? = null
        var page: String? = null
        JobFromEmailService(
            extractor = { _, known, links ->
                clients = known
                page = links.read("https://www.stedin.net/werken-bij")
                null
            },
            jobs = { error("no job") },
            clients = { listOf(stedin) },
            webSources =
                WebSourceService(
                    { "page of $it" },
                    StedinRequestService({ _, _ -> null }, { _, _ -> "" }, { _, _ -> error("no Stedin") }),
                ),
        ).createJob(email)

        assertEquals(listOf(stedin), clients)
        assertEquals("page of https://www.stedin.net/werken-bij", page)
    }
}
