package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AigenticAgent
import community.flock.eco.workday.application.aigentic.domain.model.StedinRequest
import community.flock.eco.workday.application.aigentic.domain.model.WebLogin
import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import org.junit.jupiter.api.Test
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WebSourceServiceTest {
    private val opened = mutableListOf<String>()
    private val login = WebLogin(username = "flock@stedin.example", password = "hunter2", otp = null)
    private val grantedFor = mutableListOf<Pair<AigenticAgent, String>>()

    private val stedin =
        StedinRequestService(
            passwords = { agent, url -> login.also { grantedFor += agent to url } },
            vms = { url, _ -> "page of $url" },
            extractor = { url, _ ->
                StedinRequest(
                    url = url,
                    requestNumber = "SRQ177960",
                    title = "Support Analist",
                    description = "Support voor de IT",
                    startDate = LocalDate.parse("2027-01-04"),
                    endDate = null,
                    hoursPerWeek = 36.0,
                    maxRate = null,
                    location = "Rotterdam",
                    offerDeadline = null,
                )
            },
        )

    private val service = WebSourceService({ url -> "page of $url".also { opened += url } }, stedin)

    @Test
    fun `reads a public page`() {
        assertEquals("page of https://www.stedin.net/werken-bij", service.reader().read("https://www.stedin.net/werken-bij"))
    }

    @Test
    fun `gives a Stedin VMS link to the Stedin agent, with the login granted to it`() {
        val text = service.reader().read("https://stedin-vms.my.site.com/vms/a1JQt00000Ft3uHMAR")

        assertTrue(text.contains("SRQ177960"))
        assertTrue(text.contains("Hours per week: 36.0"))
        assertEquals(emptyList(), opened)
        assertEquals(listOf(AigenticAgent.STEDIN_VMS to "https://stedin-vms.my.site.com/vms/a1JQt00000Ft3uHMAR"), grantedFor)
    }

    @Test
    fun `only opens https links to public hosts`() {
        val reader = service.reader()
        listOf(
            "http://www.stedin.net",
            "https://169.254.169.254/computeMetadata/v1/",
            "https://metadata.google.internal/computeMetadata/v1/",
            "https://localhost/admin",
            "https://browser-abc.a.run.app/function",
            "https://user:pw@www.stedin.net",
            "https://www.stedin.net:8443",
            "file:///etc/passwd",
            "not a link",
        ).forEach { assertTrue(reader.read(it).startsWith("Not read"), it) }
        assertEquals(emptyList(), opened)
    }

    @Test
    fun `opens at most a few links for one email`() {
        val reader = service.reader()
        repeat(WebSourceService.MAX_READS) { reader.read("https://www.stedin.net/$it") }

        assertTrue(reader.read("https://www.stedin.net/more").startsWith("Not read"))
        assertEquals(WebSourceService.MAX_READS, opened.size)
        assertEquals("page of https://www.stedin.net/more", service.reader().read("https://www.stedin.net/more"))
    }

    @Test
    fun `tells the agent why a page could not be read`() {
        val failing = WebSourceService({ throw WebReadException("The browser service is not set up") }, stedin)

        assertEquals(
            "Could not read https://www.stedin.net: The browser service is not set up",
            failing.reader().read("https://www.stedin.net"),
        )
    }
}
