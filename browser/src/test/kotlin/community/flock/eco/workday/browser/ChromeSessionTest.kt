package community.flock.eco.workday.browser

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import community.flock.eco.workday.browser.client.BrowserClient
import community.flock.eco.workday.browser.client.BrowserRequest
import community.flock.eco.workday.browser.client.BrowserServiceException
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.boot.builder.SpringApplicationBuilder
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.socket.config.annotation.EnableWebSocket
import org.springframework.web.socket.config.annotation.WebSocketConfigurer
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The client of Workday, the service and a real Chrome together, on two websites of this test: vms.test, which
 * the session may open, and other.test, which it may not. Needs Google Chrome, or BROWSER_EXECUTABLE.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ChromeSessionTest {
    private val requests = CopyOnWriteArrayList<String>()
    private lateinit var website: HttpServer
    private lateinit var service: ServletWebServerApplicationContext
    private lateinit var client: BrowserClient
    private val port get() = website.address.port

    @BeforeAll
    fun start() {
        website = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        website.createContext("/", ::answer)
        website.start()
        sessionPort = port
        service =
            SpringApplicationBuilder(TestService::class.java).run("--server.port=0") as ServletWebServerApplicationContext
        client = BrowserClient("http://localhost:${service.webServer.port}")
    }

    @AfterAll
    fun stop() {
        service.close()
        website.stop(0)
    }

    @BeforeEach
    fun forget() = requests.clear()

    @Test
    fun `opens, clicks and logs in on the allowed website`() {
        client.session(listOf("vms.test")) { session ->
            val login = session.page(BrowserRequest.Open(vms("/login")))
            assertTrue(login.hasLoginForm)

            val home = session.page(BrowserRequest.LogIn("willem", "geheim"))
            assertContains(home.text, "Welcome willem geheim")

            val details = home.elements.single { it.label == "See more details" }
            assertContains(session.page(BrowserRequest.Click(details.number)).text, "The full request")
        }
    }

    @Test
    fun `does not open another website, and goes on with its own`() {
        client.session(listOf("vms.test")) { session ->
            assertThrows<BrowserServiceException> { session.page(BrowserRequest.Open(other("/"))) }
            val links = session.page(BrowserRequest.Open(vms("/links")))
            listOf("Link", "Redirect", "Script", "New tab").forEach { label ->
                val page = session.page(BrowserRequest.Open(vms("/links")))
                val element = page.elements.single { it.label == label }
                assertThrows<BrowserServiceException>(label) { session.page(BrowserRequest.Click(element.number)) }
            }
            assertEquals(links.text, session.page(BrowserRequest.Open(vms("/links"))).text)
        }
        assertNothingAskedOf("other.test")
    }

    @Test
    fun `a page gets static parts from another website, but exchanges no data with it`() {
        client.session(listOf("vms.test")) { session ->
            val page = session.page(BrowserRequest.Open(vms("/data")))
            assertContains(page.text, "own data")
            assertContains(page.text, "static script")
        }
        assertEquals(listOf("other.test GET /static.js"), requests.filter { it.startsWith("other.test") })
        assertTrue(requests.contains("vms.test GET /redirect-data"))
    }

    @Test
    fun `what a session may open is fixed by its first message`() {
        client.session(listOf("vms.test")) { session ->
            val e = assertThrows<BrowserServiceException> { session.page(BrowserRequest.Start(listOf("other.test"))) }
            assertContains(e.message.orEmpty(), "cannot be changed")
            assertThrows<BrowserServiceException> { session.page(BrowserRequest.Open(other("/"))) }
        }
        assertThrows<BrowserServiceException> { client.session(emptyList()) { } }
        assertNothingAskedOf("other.test")
    }

    @Test
    fun `a session has no cookies of an earlier one`() {
        client.session(listOf("vms.test")) { it.page(BrowserRequest.Open(vms("/cookie"))) }
        client.session(listOf("vms.test")) { session ->
            assertContains(session.page(BrowserRequest.Open(vms("/cookie"))).text, "cookie: none")
            assertContains(session.page(BrowserRequest.Open(vms("/cookie"))).text, "cookie: a=1")
        }
    }

    @Test
    fun `the browser is closed when the session is`() {
        val chromes = {
            ProcessHandle
                .current()
                .descendants()
                .filter { "chrome" in it.info().command().orElse("") }
                .count()
        }
        client.session(listOf("vms.test")) {
            it.page(BrowserRequest.Open(vms("/links")))
            assertTrue(chromes() > 0)
        }
        val end = System.nanoTime() + 10_000_000_000
        while (chromes() > 0 && System.nanoTime() < end) Thread.sleep(100)
        assertEquals(0, chromes())
    }

    private fun assertNothingAskedOf(host: String) = assertFalse(requests.any { it.startsWith(host) }, "$requests")

    private fun vms(path: String) = "http://vms.test:$port$path"

    private fun other(path: String) = "http://other.test:$port$path"

    private fun answer(exchange: HttpExchange) {
        val host = exchange.requestHeaders.getFirst("Host").substringBefore(':')
        val path = exchange.requestURI.path
        val body = exchange.requestBody.readAllBytes().decodeToString()
        if (path != "/favicon.ico") requests += "$host ${exchange.requestMethod} $path"
        val html =
            when (path) {
                "/login" ->
                    "<form method=post action=/home><input name=u><input type=password name=p><button>Log in</button></form>"
                "/home" ->
                    "<p>Welcome ${body.split('&').joinToString(" ") { it.substringAfter('=') }}</p><a href=/details>See more details</a>"
                "/details" -> "The full request"
                "/links" ->
                    """
                    <a href="${other("/")}">Link</a>
                    <a href="/redirect">Redirect</a>
                    <button onclick="location.href='${other("/")}'">Script</button>
                    <button onclick="window.open('${other("/")}')">New tab</button>
                    """
                "/data" ->
                    """
                    <p id=own></p><p id=static></p><iframe src="${other("/frame")}"></iframe>
                    <script src="${other("/static.js")}"></script>
                    <script>
                      fetch('/own').then((r) => r.text()).then((t) => { own.textContent = t; });
                      fetch('${other("/collect")}', { mode: 'no-cors' }).catch(() => {});
                      fetch('${other("/collect")}', { mode: 'no-cors', method: 'POST', body: 'x' }).catch(() => {});
                      fetch('/redirect-data', { mode: 'no-cors' }).catch(() => {});
                      navigator.sendBeacon('${other("/beacon")}', 'x');
                      new WebSocket('${other("/socket").replace("http", "ws")}');
                    </script>
                    """
                "/own" -> "own data"
                "/static.js" -> "document.getElementById('static').textContent = 'static script'"
                "/cookie" -> "cookie: ${exchange.requestHeaders.getFirst("Cookie") ?: "none"}"
                else -> "Page $path of $host"
            }
        if (path == "/cookie") exchange.responseHeaders.add("Set-Cookie", "a=1")
        exchange.responseHeaders.add("Content-Type", if (path.endsWith(".js")) "text/javascript" else "text/html")
        val bytes = html.toByteArray()
        if (path.startsWith("/redirect")) {
            exchange.responseHeaders.add("Location", other("/after$path"))
            exchange.sendResponseHeaders(302, -1)
        } else {
            exchange.sendResponseHeaders(200, bytes.size.toLong())
            exchange.responseBody.write(bytes)
        }
        exchange.close()
    }

    /** The service with a Chrome that finds the websites of this test, which are not on https. */
    @Configuration
    @EnableAutoConfiguration
    @EnableWebSocket
    class TestService {
        @Bean
        fun sessions() =
            WebSocketConfigurer { registry ->
                registry.addHandler(
                    SessionHandler { hosts ->
                        ChromeSession.start(
                            executable = System.getenv("BROWSER_EXECUTABLE").orEmpty(),
                            allowed = AllowedAddresses(hosts) { it.contains(".test:$sessionPort/") },
                            arguments = listOf("--host-resolver-rules=MAP *.test 127.0.0.1", "--no-proxy-server"),
                        )
                    },
                    BrowserClient.SESSIONS_PATH,
                )
            }
    }

    companion object {
        private var sessionPort = 0
    }
}
