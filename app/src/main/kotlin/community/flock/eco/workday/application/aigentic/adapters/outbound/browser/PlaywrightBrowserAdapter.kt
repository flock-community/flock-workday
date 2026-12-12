package community.flock.eco.workday.application.aigentic.adapters.outbound.browser

import com.microsoft.playwright.Browser
import com.microsoft.playwright.BrowserType
import com.microsoft.playwright.Locator
import com.microsoft.playwright.Page
import com.microsoft.playwright.Playwright
import com.microsoft.playwright.PlaywrightException
import com.microsoft.playwright.options.LoadState
import com.microsoft.playwright.options.WaitUntilState
import community.flock.eco.workday.application.aigentic.domain.model.PageElement
import community.flock.eco.workday.application.aigentic.domain.model.WebLogin
import community.flock.eco.workday.application.aigentic.domain.model.WebPage
import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserPort
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserSessionPort
import community.flock.eco.workday.application.config.properties.InboxProperties
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URI
import java.nio.file.Paths

/**
 * Chrome, driven by Playwright. The container image has Google Chrome (docker/base/Dockerfile); elsewhere
 * flock.eco.workday.inbox.browser-executable can name another Chrome or Chromium. Every session gets a
 * browser of its own, without cookies of an earlier one, and closes it afterwards. The main frame is
 * kept on the allowed host: the browser does not navigate to another one. A link that would open a new
 * tab opens in the same one. What the page shows is read with the scripts in resources/aigentic/browser.
 */
class PlaywrightBrowserAdapter(
    private val properties: InboxProperties,
) : BrowserPort {
    override fun <T> session(
        allowedHost: String,
        block: (BrowserSessionPort) -> T,
    ): T =
        try {
            // The browser is in the image: Playwright does not download one
            Playwright.create(Playwright.CreateOptions().setEnv(mapOf("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD" to "1"))).use { playwright ->
                playwright.chromium().launch(launchOptions()).use { browser ->
                    browser.newContext(Browser.NewContextOptions().setLocale("nl-NL").setViewportSize(1400, 1000)).use { context ->
                        // Every page of the context, popups too, is held to the allowed host
                        context.route("**/*") { route ->
                            val request = route.request()
                            // A request of a service worker has no frame
                            val mainFrame = runCatching { request.frame().parentFrame() == null }.getOrDefault(false)
                            if (request.isNavigationRequest && mainFrame && hostOf(request.url()) != allowedHost) {
                                route.abort("blockedbyclient")
                            } else {
                                route.resume()
                            }
                        }
                        // A link or script that opens a new tab opens in the same tab: the agent reads one tab
                        context.addInitScript(SCRIPTS.getValue("same-tab.js"))
                        val page = context.newPage()
                        // The agent reads one page: a popup or new tab that opens anyway is closed
                        context.onPage { opened -> if (opened != page) opened.close() }
                        block(PlaywrightSession(page, allowedHost))
                    }
                }
            }
        } catch (e: PlaywrightException) {
            throw WebReadException("The browser failed: ${e.firstLine()}")
        }

    private fun launchOptions(): BrowserType.LaunchOptions =
        BrowserType
            .LaunchOptions()
            .setHeadless(true)
            // The container runs as root, with a small /dev/shm
            .setArgs(listOf("--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu"))
            .apply {
                val executable = properties.browserExecutable.trim()
                if (executable.isEmpty()) setChannel("chrome") else setExecutablePath(Paths.get(executable))
            }

    private class PlaywrightSession(
        private val page: Page,
        private val allowedHost: String,
    ) : BrowserSessionPort {
        override fun open(url: String): WebPage =
            act { page.navigate(url, Page.NavigateOptions().setTimeout(45_000.0).setWaitUntil(WaitUntilState.DOMCONTENTLOADED)) }

        override fun click(element: Int): WebPage = act { element(element).click(Locator.ClickOptions().setTimeout(10_000.0)) }

        override fun type(
            element: Int,
            text: String,
        ): WebPage = act { element(element).fill(text, Locator.FillOptions().setTimeout(10_000.0)) }

        override fun logIn(login: WebLogin): WebPage =
            act {
                val form = loginFields()
                if ("password" in form) {
                    if ("username" in form) loginField("username").fill(login.username)
                    loginField("password").fill(login.password)
                    loginField("password").press("Enter")
                    settle()
                }
                // A website can ask a one-time password right away or after the password
                val code = if ("code" in form) form else loginFields()
                when {
                    "code" in code && login.otp != null -> {
                        loginField("code").fill(login.otp)
                        loginField("code").press("Enter")
                    }
                    "password" !in form && "code" !in code -> throw WebReadException("This page has no login form")
                }
            }

        private fun element(number: Int): Locator = page.locator("[data-agent-element=\"$number\"]").first()

        private fun loginField(name: String): Locator = page.locator("[data-agent-login=$name]").first()

        private fun loginFields(): Set<String> = evaluate("login-form.js").split(',').filter { it.isNotEmpty() }.toSet()

        /** Does [action], waits until the page is done and gives it. */
        private fun act(action: () -> Unit): WebPage {
            try {
                action()
            } catch (e: PlaywrightException) {
                throw WebReadException(e.firstLine())
            }
            settle()
            stayOnAllowedHost()
            return snapshot()
        }

        /**
         * The route blocks every navigation to another host, but not a redirect of the server: a page
         * that ends on another host (or on an error page) is left, and not read.
         */
        private fun stayOnAllowedHost() {
            val url = page.url()
            val host = hostOf(url)
            if (host == allowedHost) return
            // A blocked navigation ends on the error page of Chrome (chrome-error://chromewebdata)
            runCatching { page.navigate("about:blank") }
            val why =
                if (host == null || !url.startsWith("http")) {
                    "The page could not be opened, or it leads to another website"
                } else {
                    "The page went to $host, another website"
                }
            throw WebReadException("$why: it is not read. Open a page of $allowedHost to go on")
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

        private fun snapshot(): WebPage {
            val json =
                try {
                    evaluate("snapshot.js")
                } catch (e: PlaywrightException) {
                    // The page can still be navigating: once more when it is done
                    settle()
                    runCatching { evaluate("snapshot.js") }.getOrElse { throw WebReadException(e.firstLine()) }
                }
            val snapshot = Json.parseToJsonElement(json).jsonObject
            return WebPage(
                url = snapshot.getValue("url").jsonPrimitive.content,
                title = snapshot.getValue("title").jsonPrimitive.content,
                text = snapshot.getValue("text").jsonPrimitive.content,
                elements =
                    snapshot.getValue("elements").jsonArray.map {
                        val element = it.jsonObject
                        PageElement(
                            number = element.getValue("number").jsonPrimitive.int,
                            kind = element.getValue("kind").jsonPrimitive.content,
                            label = element.getValue("label").jsonPrimitive.content,
                        )
                    },
                hasLoginForm = snapshot.getValue("hasLoginForm").jsonPrimitive.boolean,
            )
        }

        private fun evaluate(script: String): String = page.evaluate(SCRIPTS.getValue(script)) as String
    }

    companion object {
        private const val SETTLE_ROUNDS = 6

        /** The scripts, called as a function: without their comment and the semicolon the formatter adds. */
        private val SCRIPTS =
            listOf("snapshot.js", "login-form.js", "same-tab.js").associateWith { name ->
                val source =
                    checkNotNull(PlaywrightBrowserAdapter::class.java.getResource("/aigentic/browser/$name")) { "No browser script $name" }
                        .readText()
                        .lineSequence()
                        .filterNot { it.trimStart().startsWith("//") }
                        .joinToString("\n")
                        .trim()
                        .removeSuffix(";")
                "($source)()"
            }

        private fun hostOf(url: String): String? = runCatching { URI(url).host?.lowercase() }.getOrNull()

        private fun PlaywrightException.firstLine(): String =
            message
                ?.lineSequence()
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
    }
}
