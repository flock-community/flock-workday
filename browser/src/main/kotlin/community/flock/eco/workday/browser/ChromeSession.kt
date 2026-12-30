package community.flock.eco.workday.browser

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.microsoft.playwright.Browser
import com.microsoft.playwright.BrowserContext
import com.microsoft.playwright.BrowserType
import com.microsoft.playwright.Locator
import com.microsoft.playwright.Page
import com.microsoft.playwright.Playwright
import com.microsoft.playwright.PlaywrightException
import com.microsoft.playwright.options.LoadState
import com.microsoft.playwright.options.ServiceWorkerPolicy
import com.microsoft.playwright.options.WaitUntilState
import community.flock.eco.workday.browser.client.BrowserRequest
import community.flock.eco.workday.browser.client.BrowserResponse
import community.flock.eco.workday.browser.client.Element
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.slf4j.LoggerFactory
import java.nio.file.Paths

/**
 * Chrome, driven by Playwright. Every session gets a browser of its own, without cookies of an earlier
 * one. Everything its pages request is checked against [allowed], redirects included, and what is not
 * allowed never leaves the browser. A link that would open a new tab opens in the same one. What the page
 * shows is read with the scripts in resources/scripts.
 */
class ChromeSession private constructor(
    private val playwright: Playwright,
    context: BrowserContext,
    private val allowed: AllowedAddresses,
) : BrowserSession {
    private val page: Page
    private val blockedHosts = mutableSetOf<String>()

    init {
        // Every page of the context, popups too
        context.route("**/*") { route ->
            val request = route.request()
            if (allowed.allows(request.url(), request.method(), request.resourceType())) {
                route.resume()
            } else {
                blocked(request.url(), request.resourceType())
                route.abort("blockedbyclient")
            }
        }
        context.routeWebSocket({ url -> !allowed.allows(url) }) { socket ->
            blocked(socket.url(), "websocket")
            socket.close()
        }
        // A link or script that opens a new tab opens in the same tab: the agent reads one tab
        context.addInitScript(SCRIPTS.getValue("same-tab.js"))
        page = context.newPage()
        // The agent reads one page: a popup or new tab that opens anyway is closed
        context.onPage { opened -> if (opened != page) opened.close() }
        checkRedirects(context)
    }

    /**
     * Playwright's route sees the first address of a request, not where the server redirects it to. The
     * DevTools protocol pauses every hop: a page or data that is redirected to another host is not requested there.
     */
    private fun checkRedirects(context: BrowserContext) {
        val devTools = context.newCDPSession(page)
        devTools.on("Fetch.requestPaused") { event ->
            val url = event.getAsJsonObject("request").get("url").asString
            val answer = JsonObject().apply { add("requestId", event.get("requestId")) }
            if (allowed.allows(url)) {
                devTools.send("Fetch.continueRequest", answer)
            } else {
                blocked(url, event.get("resourceType").asString.lowercase())
                devTools.send("Fetch.failRequest", answer.apply { addProperty("errorReason", "BlockedByClient") })
            }
        }
        val patterns = JsonArray()
        listOf("Document", "XHR", "Fetch").forEach { type ->
            patterns.add(JsonObject().apply { addProperty("resourceType", type) })
        }
        devTools.send("Fetch.enable", JsonObject().apply { add("patterns", patterns) })
    }

    /** Tells in the log what a website asked for and did not get, once per host: only the host, as an address can hold a session. */
    private fun blocked(
        url: String,
        resourceType: String,
    ) {
        val host = AllowedAddresses.hostOf(url) ?: "an unreadable address"
        if (blockedHosts.add(
                "$resourceType $host",
            )
        ) {
            logger.info("Blocked a request ($resourceType) to $host: the session is held to ${allowed.hosts}")
        }
    }

    override fun open(url: String): BrowserResponse.Page {
        if (!allowed.allows(
                url,
            )
        ) {
            throw BrowserException("Not opened: this session can only open https pages of ${allowed.hosts.joinToString()}")
        }
        return act { page.navigate(url, Page.NavigateOptions().setTimeout(45_000.0).setWaitUntil(WaitUntilState.DOMCONTENTLOADED)) }
    }

    override fun click(element: Int): BrowserResponse.Page = act { element(element).click(Locator.ClickOptions().setTimeout(10_000.0)) }

    override fun type(
        element: Int,
        text: String,
    ): BrowserResponse.Page = act { element(element).fill(text, Locator.FillOptions().setTimeout(10_000.0)) }

    override fun logIn(login: BrowserRequest.LogIn): BrowserResponse.Page {
        // The login is for a page of the session, never for an error page or an empty one
        stayOnAllowedHost()
        return act {
            val form = loginFields()
            if ("password" in form) {
                if ("username" in form) loginField("username").fill(login.username)
                loginField("password").fill(login.password)
                loginField("password").press("Enter")
                settle()
            }
            // A website can ask a one-time password right away or after the password
            val code = if ("code" in form) form else loginFields()
            val otp = login.otp
            when {
                "code" in code && otp != null -> {
                    loginField("code").fill(otp)
                    loginField("code").press("Enter")
                }
                "password" !in form && "code" !in code -> throw BrowserException("This page has no login form")
            }
        }
    }

    override fun close() = playwright.close()

    private fun element(number: Int): Locator = page.locator("[data-agent-element=\"$number\"]").first()

    private fun loginField(name: String): Locator = page.locator("[data-agent-login=$name]").first()

    private fun loginFields(): Set<String> = evaluate("login-form.js").split(',').filter { it.isNotEmpty() }.toSet()

    /** Does [action], waits until the page is done and gives it. */
    private fun act(action: () -> Unit): BrowserResponse.Page {
        try {
            action()
            settle()
            stayOnAllowedHost()
            return snapshot()
        } catch (e: PlaywrightException) {
            // A blocked navigation fails or ends on the error page of Chrome: that says more than the error
            stayOnAllowedHost()
            throw BrowserException(e.firstLine())
        }
    }

    /** The browser cannot get to a page of another host: what is left is the error page of Chrome (chrome-error://chromewebdata). */
    private fun stayOnAllowedHost() {
        val url = page.url()
        if (url == "about:blank" || !allowed.allows(url)) {
            runCatching { page.navigate("about:blank") }
            throw BrowserException(
                "The page could not be opened, or it leads to another website: it is not read. " +
                    "Open a page of ${allowed.hosts.joinToString()} to go on",
            )
        }
    }

    /** Waits until the address stops changing: a login goes through a few redirects. */
    private fun settle() {
        repeat(SETTLE_ROUNDS) {
            val before = page.url()
            runCatching { page.waitForLoadState(LoadState.LOAD, Page.WaitForLoadStateOptions().setTimeout(15_000.0)) }
            runCatching { page.waitForLoadState(LoadState.NETWORKIDLE, Page.WaitForLoadStateOptions().setTimeout(10_000.0)) }
            page.waitForTimeout(1_000.0)
            if (page.url() == before) return
        }
    }

    private fun snapshot(): BrowserResponse.Page {
        val json =
            try {
                evaluate("snapshot.js")
            } catch (_: PlaywrightException) {
                // The page can still be navigating: once more when it is done
                settle()
                stayOnAllowedHost()
                evaluate("snapshot.js")
            }
        val snapshot = Json.parseToJsonElement(json).jsonObject
        return BrowserResponse.Page(
            url = snapshot.getValue("url").jsonPrimitive.content,
            title = snapshot.getValue("title").jsonPrimitive.content,
            text = snapshot.getValue("text").jsonPrimitive.content,
            elements =
                snapshot.getValue("elements").jsonArray.map {
                    val element = it.jsonObject
                    Element(
                        number = element.getValue("number").jsonPrimitive.int,
                        kind = element.getValue("kind").jsonPrimitive.content,
                        label = element.getValue("label").jsonPrimitive.content,
                    )
                },
            hasLoginForm = snapshot.getValue("hasLoginForm").jsonPrimitive.boolean,
        )
    }

    private fun evaluate(script: String): String = page.evaluate(SCRIPTS.getValue(script)) as String

    companion object {
        private const val SETTLE_ROUNDS = 6
        private val logger = LoggerFactory.getLogger(ChromeSession::class.java)

        // The container runs as root, with a small /dev/shm
        private val ARGUMENTS = listOf("--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu")

        /** Starts [executable], or the installed Google Chrome when it is empty, for a session that is held to [allowed]. */
        fun start(
            executable: String,
            allowed: AllowedAddresses,
            arguments: List<String> = emptyList(),
        ): ChromeSession {
            // The browser is in the image: Playwright does not download one
            val playwright = Playwright.create(Playwright.CreateOptions().setEnv(mapOf("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD" to "1")))
            try {
                val options = BrowserType.LaunchOptions().setHeadless(true).setArgs(ARGUMENTS + arguments)
                if (executable.isBlank()) options.setChannel("chrome") else options.setExecutablePath(Paths.get(executable.trim()))
                val context =
                    playwright.chromium().launch(options).newContext(
                        Browser
                            .NewContextOptions()
                            .setLocale("nl-NL")
                            .setViewportSize(1400, 1000)
                            // The requests of a service worker cannot be checked
                            .setServiceWorkers(ServiceWorkerPolicy.BLOCK),
                    )
                return ChromeSession(playwright, context, allowed)
            } catch (e: PlaywrightException) {
                playwright.close()
                throw BrowserException("The browser failed: ${e.firstLine()}")
            }
        }

        /** The scripts, called as a function: without their comment and the semicolon the formatter adds. */
        private val SCRIPTS =
            listOf("snapshot.js", "login-form.js", "same-tab.js").associateWith { name ->
                val source =
                    checkNotNull(ChromeSession::class.java.getResource("/scripts/$name")) { "No browser script $name" }
                        .readText()
                        .lineSequence()
                        .filterNot { it.trimStart().startsWith("//") }
                        .joinToString("\n")
                        .trim()
                        .removeSuffix(";")
                "($source)()"
            }

        private fun PlaywrightException.firstLine(): String =
            message
                ?.lineSequence()
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
    }
}
