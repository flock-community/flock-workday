package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AigenticAgent
import community.flock.eco.workday.application.aigentic.domain.model.BrowserTools
import community.flock.eco.workday.application.aigentic.domain.model.PageElement
import community.flock.eco.workday.application.aigentic.domain.model.WebLogin
import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserPort
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserSessionPort
import community.flock.eco.workday.application.aigentic.domain.ports.PasswordPort
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BrowserServiceTest {
    private val request = "https://stedin-vms.my.site.com/vms/a1JQt00000Ft3uHMAR"
    private val login = WebLogin(username = "info@flock.example", password = "hunter2", otp = null)

    private val requestPage =
        page(
            request,
            text = "Aanvraag SRQ177960",
            elements =
                listOf(
                    PageElement(1, "link", "Volledig document tonen »"),
                    PageElement(2, "input submit", "Aanbieden (2)"),
                    PageElement(3, "input search", "dt-search-0"),
                    PageElement(4, "input password", "pw"),
                    PageElement(5, "link", "Uitloggen"),
                ),
            hasLoginForm = true,
        )
    private val fullDocument = "$request#full"
    private val browser = FakeBrowser(mapOf(request to requestPage), mapOf((request to 1) to fullDocument))

    /** Runs [steps] as the agent, and gives what each answered. */
    private fun browse(
        url: String = request,
        passwords: PasswordPort = PasswordPort { _, _ -> null },
        steps: (BrowserTools) -> List<String>,
    ): List<String> {
        var answers = emptyList<String>()
        BrowserService(browser, { _, _, tools -> steps(tools).also { answers = it }.last() }, passwords).browse(url, "find the job")
        return answers
    }

    @Test
    fun `opens the link and gives what the agent found`() {
        val found = browserService(browser).browse(request, "find the job")

        assertTrue(found.contains("Aanvraag SRQ177960"))
        assertEquals(listOf("stedin-vms.my.site.com"), browser.hosts)
    }

    @Test
    fun `only browses https links to public websites`() {
        listOf("http://stedin-vms.my.site.com/x", "https://169.254.169.254/latest", "https://metadata.google.internal/x").forEach {
            assertTrue(browserService(browser).browse(it, "goal").startsWith("Not read"), it)
        }
        assertEquals(emptyList<String>(), browser.hosts)
    }

    @Test
    fun `stays on the website of the link`() {
        val answers =
            browse { listOf(it.open(request), it.open("https://www.example.com/"), it.open("https://stedin-vms.my.site.com/vms/s/")) }

        assertTrue(answers[1].startsWith("Not opened"))
        assertTrue(answers[2].startsWith("Page: https://stedin-vms.my.site.com/vms/s/"))
        assertEquals(listOf("open $request", "open https://stedin-vms.my.site.com/vms/s/"), browser.actions)
    }

    @Test
    fun `clicks what shows information, but not what offers, sends or logs out`() {
        val answers = browse { listOf(it.open(request), it.click(2), it.click(5), it.click(9), it.click(1)) }

        assertTrue(answers[1].startsWith("Not clicked"))
        assertTrue(answers[2].startsWith("Not clicked"))
        assertTrue(answers[3].startsWith("There is no element 9"))
        assertTrue(answers[4].startsWith("Page: $fullDocument"))
        assertEquals(listOf("open $request", "click 1"), browser.actions)
    }

    @Test
    fun `types in text fields, never in a password field`() {
        val answers = browse { listOf(it.open(request), it.type(4, "hunter2"), it.type(1, "x"), it.type(3, "SRQ177960")) }

        assertTrue(answers[1].startsWith("Not typed"))
        assertTrue(answers[2].startsWith("Not typed"))
        assertEquals(listOf("open $request", "type 3 SRQ177960"), browser.actions)
    }

    @Test
    fun `logs in with the login of the password manager for the website of the page`() {
        val asked = mutableListOf<Pair<AigenticAgent, String>>()
        val answers =
            browse(passwords = { agent, url -> login.also { asked += agent to url } }) { listOf(it.open(request), it.logIn()) }

        assertEquals(listOf(AigenticAgent.BROWSER to request), asked)
        assertEquals(login, browser.loggedInWith)
        assertFalse(answers.any { it.contains("hunter2") })
    }

    @Test
    fun `tells the agent when the password manager has no login for the website`() {
        val answers = browse { listOf(it.logIn(), it.open(request), it.logIn()) }

        assertEquals("Open a page first", answers[0])
        assertTrue(answers[2].contains("has no login for stedin-vms.my.site.com"))
        assertNull(browser.loggedInWith)
    }

    @Test
    fun `stops the agent after a number of actions`() {
        val answers = browse { tools -> (1..BrowserService.MAX_ACTIONS + 1).map { tools.open(request) } }

        assertTrue(answers.last().startsWith("Stop"))
        assertEquals(BrowserService.MAX_ACTIONS, browser.actions.size)
    }

    @Test
    fun `tells why the website could not be read`() {
        val broken =
            object : BrowserPort {
                override fun <T> session(
                    allowedHost: String,
                    block: (BrowserSessionPort) -> T,
                ): T = throw WebReadException("The browser failed: Chrome is not installed")
            }

        assertEquals(
            "Could not read $request: The browser failed: Chrome is not installed",
            BrowserService(broken, { _, _, _ -> "" }, { _, _ -> null }).browse(request, "goal"),
        )
    }

    @Test
    fun `shows the agent no session of the address`() {
        val frontdoor = "https://stedin-vms.my.site.com/vms/secur/frontdoor.jsp?allp=1&sid=00DD0000000lpU3!AQEAQ&retURL=%2Fvms"

        val described = page(frontdoor, text = "Aanvragen").describe()

        assertTrue(described.contains("sid=***"))
        assertTrue(described.contains("retURL=%2Fvms"))
        assertFalse(described.contains("00DD0000000lpU3"))
    }
}
