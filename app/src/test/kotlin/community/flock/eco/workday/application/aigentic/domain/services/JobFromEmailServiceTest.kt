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
import kotlin.test.assertTrue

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
    private val webSources = WebSourceService(browserService())

    private fun service(job: EmailJob?) =
        JobFromEmailService(
            extractor = { _, _, _, _ -> job },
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
            rateMin = 85.0,
            rateMax = 95.0,
            clientCode = "stedin",
            reference = " SRQ177960 ",
            deadline = Instant.parse("2026-12-18T11:00:00Z"),
        )

    @Test
    fun `creates the job the agent read`() {
        assertEquals("code", service(job).createJob(email))
        assertEquals(
            listOf(job.copy(title = "Support Analist", description = "Support voor de IT", reference = "SRQ177960")),
            created,
        )
    }

    @Test
    fun `takes the full text of the request the browser agent kept as the description`() {
        val link = "https://stedin-vms.my.site.com/vms/a1JQt00000Ft3uHMAR"
        val fullText = "Support Analist\n\nWij zoeken een support analist voor 36 uur per week.\nEisen: SQL, ITIL"
        val reading =
            WebSourceService(
                browserService(
                    browser = FakeBrowser(mapOf(link to page(link, text = fullText))),
                    agent = { url, _, tools, _ ->
                        tools.open(url)
                        tools.keepPage(null, null)
                        "Support Analist"
                    },
                ),
            )

        JobFromEmailService(
            extractor = { _, _, links, trace ->
                links.read(link, trace)
                job
            },
            jobs = { "code".also { _ -> created += it } },
            clients = { listOf(stedin) },
            webSources = reading,
        ).createJob(email)

        assertEquals(fullText, created.single().description)
        assertEquals("Support Analist", created.single().title)
    }

    @Test
    fun `cuts a description to what the job can hold`() {
        service(job.copy(description = "x".repeat(JobFromEmailService.MAX_DESCRIPTION_LENGTH + 10))).createJob(email)

        assertEquals(JobFromEmailService.MAX_DESCRIPTION_LENGTH, created.single().description.length)
    }

    @Test
    fun `creates no job when the email asks for no work`() {
        assertNull(service(null).createJob(email))
        assertEquals(emptyList(), created)
    }

    @Test
    fun `leaves out what the job slice would refuse, instead of failing the email`() {
        service(
            job.copy(title = " ", endDate = LocalDate.parse("2026-12-01"), rateMin = -1.0, clientCode = "eneco", reference = " "),
        ).createJob(email)

        val stored = created.single()
        assertEquals("Nieuwe aanvraag SRQ177960 Support Analist", stored.title)
        assertNull(stored.endDate)
        assertNull(stored.rateMin)
        assertEquals(95.0, stored.rateMax)
        assertNull(stored.clientCode)
        assertNull(stored.reference)
        assertEquals(job.startDate, stored.startDate)
    }

    @Test
    fun `leaves out a highest rate below the lowest`() {
        service(job.copy(rateMin = 95.0, rateMax = 85.0)).createJob(email)

        assertEquals(95.0, created.single().rateMin)
        assertNull(created.single().rateMax)
    }

    @Test
    fun `gives the agent the known clients and a link reader`() {
        var clients: List<AigenticClient>? = null
        var page: String? = null
        JobFromEmailService(
            extractor = { _, known, links, trace ->
                clients = known
                page = links.read("https://www.stedin.net/werken-bij", trace)
                null
            },
            jobs = { error("no job") },
            clients = { listOf(stedin) },
            webSources = WebSourceService(browserService(agent = { url, _, _, _ -> "page of $url" })),
        ).createJob(email)

        assertEquals(listOf(stedin), clients)
        assertTrue(page!!.startsWith("page of https://www.stedin.net/werken-bij"))
    }
}
