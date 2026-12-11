package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.StedinRequest
import community.flock.eco.workday.application.aigentic.domain.model.WebLogin
import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StedinRequestServiceTest {
    private val url = "https://stedin-vms.my.site.com/vms/a1JQt00000Ft3uHMAR"
    private val login = WebLogin(username = "flock@stedin.example", password = "hunter2", otp = "123456")

    private fun request(url: String) = StedinRequest(url, "SRQ177960", null, null, null, null, null, null, null, null)

    @Test
    fun `logs in with the granted login and reads the request out of the page`() {
        var usedLogin: WebLogin? = null
        var readPage: String? = null
        val service =
            StedinRequestService(
                passwords = { _, _ -> login },
                vms = { _, used -> "page".also { _ -> usedLogin = used } },
                extractor = { url, page -> request(url).also { readPage = page } },
            )

        assertEquals(request(url), service.read(url))
        assertEquals(login, usedLogin)
        assertEquals("page", readPage)
    }

    @Test
    fun `needs a login granted to the Stedin agent`() {
        val service = StedinRequestService({ _, _ -> null }, { _, _ -> error("not opened") }, { _, _ -> error("not read") })

        val exception = assertThrows<WebReadException> { service.read(url) }
        assertTrue(exception.message.contains("stedin-vms"))
    }

    @Test
    fun `only reads pages of the Stedin VMS`() {
        val service = StedinRequestService({ _, _ -> login }, { _, _ -> error("not opened") }, { _, _ -> error("not read") })

        assertThrows<WebReadException> { service.read("https://stedin-vms.evil.example/vms/a1JQt00000Ft3uHMAR") }
        assertFalse(StedinRequestService.isStedinVms("http://stedin-vms.my.site.com/vms/x"))
        assertTrue(StedinRequestService.isStedinVms(url))
    }

    @Test
    fun `a login does not show its password`() {
        assertFalse(login.toString().contains("hunter2"))
    }
}
