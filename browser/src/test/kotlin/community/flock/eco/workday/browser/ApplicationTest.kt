package community.flock.eco.workday.browser

import community.flock.eco.workday.browser.client.BrowserClient
import community.flock.eco.workday.browser.client.BrowserRequest
import community.flock.eco.workday.browser.client.BrowserServiceException
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import kotlin.test.assertContains

/** The service as it is deployed. Needs Google Chrome, or BROWSER_EXECUTABLE. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApplicationTest(
    @LocalServerPort private val port: Int,
) {
    @Test
    fun `starts a browser that opens only the website it was given`() {
        BrowserClient("http://localhost:$port").session(listOf("stedin-vms.my.site.com")) { session ->
            listOf("https://example.com/", "http://stedin-vms.my.site.com/", "file:///etc/passwd").forEach { url ->
                val e = assertThrows<BrowserServiceException>(url) { session.page(BrowserRequest.Open(url)) }
                assertContains(e.message.orEmpty(), "can only open https pages of stedin-vms.my.site.com")
            }
        }
    }
}
