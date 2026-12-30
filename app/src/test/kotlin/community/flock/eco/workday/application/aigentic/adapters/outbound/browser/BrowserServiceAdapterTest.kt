package community.flock.eco.workday.application.aigentic.adapters.outbound.browser

import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import community.flock.eco.workday.application.config.properties.InboxProperties
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class BrowserServiceAdapterTest {
    @Test
    fun `without a browser service no website is read, and the agent is told so`() {
        val e =
            assertThrows<WebReadException> {
                BrowserServiceAdapter(
                    InboxProperties(),
                ).session("example.com") { it.open("https://example.com") }
            }
        assertEquals("The browser service is not set up", e.message)
    }

    @Test
    fun `a browser service that is down is a website that cannot be read`() {
        val adapter = BrowserServiceAdapter(InboxProperties(browserUrl = "http://localhost:1"))
        val e = assertThrows<WebReadException> { adapter.session("example.com") { it.open("https://example.com") } }
        assertEquals("The browser service could not be reached", e.message)
    }
}
