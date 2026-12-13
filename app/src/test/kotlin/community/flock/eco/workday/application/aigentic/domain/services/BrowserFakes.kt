package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.PageElement
import community.flock.eco.workday.application.aigentic.domain.model.WebLogin
import community.flock.eco.workday.application.aigentic.domain.model.WebPage
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserAgentPort
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserPort
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserSessionPort
import community.flock.eco.workday.application.aigentic.domain.ports.PasswordPort

/** A browser that serves [pages] by address; clicking element n of a page opens the address in [links] for it. */
class FakeBrowser(
    private val pages: Map<String, WebPage> = emptyMap(),
    private val links: Map<Pair<String, Int>, String> = emptyMap(),
) : BrowserPort,
    BrowserSessionPort {
    val actions = mutableListOf<String>()
    val hosts = mutableListOf<String>()
    var loggedInWith: WebLogin? = null
    private var current: WebPage? = null

    override fun <T> session(
        allowedHost: String,
        block: (BrowserSessionPort) -> T,
    ): T = block(this).also { hosts += allowedHost }

    override fun open(url: String): WebPage = go(url).also { actions += "open $url" }

    override fun click(element: Int): WebPage = go(checkNotNull(links[current!!.url to element])).also { actions += "click $element" }

    override fun type(
        element: Int,
        text: String,
    ): WebPage = current!!.also { actions += "type $element $text" }

    override fun logIn(login: WebLogin): WebPage =
        current!!.also {
            loggedInWith = login
            actions += "logIn"
        }

    private fun go(url: String): WebPage = (pages[url] ?: page(url)).also { current = it }
}

fun page(
    url: String,
    text: String = "Page $url",
    elements: List<PageElement> = emptyList(),
    hasLoginForm: Boolean = false,
) = WebPage(url = url, title = "Title", text = text, elements = elements, hasLoginForm = hasLoginForm)

fun browserService(
    browser: FakeBrowser = FakeBrowser(),
    passwords: PasswordPort = PasswordPort { null },
    agent: BrowserAgentPort = BrowserAgentPort { url, _, tools, _ -> tools.open(url) },
) = BrowserService(browser, agent, passwords)

/** The run of an assignment agent for an email, as the agent that asks for a link or a browse in the tests. */
val assignmentRun = AgentTrace(traceId = "email:a", agent = AgentTrace.ASSIGNMENT_AGENT, runId = "assignment-run")
