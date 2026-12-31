package community.flock.eco.workday.application.aigentic.adapters.outbound.browser

import community.flock.eco.workday.application.aigentic.domain.model.PageElement
import community.flock.eco.workday.application.aigentic.domain.model.WebLogin
import community.flock.eco.workday.application.aigentic.domain.model.WebPage
import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserPort
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserSessionPort
import community.flock.eco.workday.application.config.properties.InboxProperties
import community.flock.eco.workday.browser.client.BrowserClient
import community.flock.eco.workday.browser.client.BrowserRequest
import community.flock.eco.workday.browser.client.BrowserServiceException
import community.flock.eco.workday.browser.client.GoogleIdentity
import org.slf4j.LoggerFactory

/**
 * The Chrome of the browser service (the browser module), which runs in a container of its own at
 * flock.eco.workday.inbox.browser-url. The agent stays here and sends one action at a time. The service is
 * told at the start which host the session may open, and holds the browser to it: nothing that an agent or
 * a page says later can change that.
 */
class BrowserServiceAdapter(
    private val properties: InboxProperties,
) : BrowserPort {
    override fun <T> session(
        allowedHost: String,
        block: (BrowserSessionPort) -> T,
    ): T {
        if (properties.browserUrl.isBlank()) {
            logger.warn("No website is read: flock.eco.workday.inbox.browser-url is not set")
            throw WebReadException("The browser service is not set up")
        }
        return translated {
            BrowserClient(properties.browserUrl, GoogleIdentity::idToken).session(listOf(allowedHost)) { block(RemoteSession(it)) }
        }
    }

    private class RemoteSession(
        private val session: BrowserClient.Session,
    ) : BrowserSessionPort {
        override fun open(url: String): WebPage = page(BrowserRequest.Open(url))

        override fun click(element: Int): WebPage = page(BrowserRequest.Click(element))

        override fun type(
            element: Int,
            text: String,
        ): WebPage = page(BrowserRequest.Type(element, text))

        override fun logIn(login: WebLogin): WebPage = page(BrowserRequest.LogIn(login.username, login.password, login.otp))

        private fun page(request: BrowserRequest): WebPage =
            translated {
                val page = session.page(request)
                WebPage(
                    url = page.url,
                    title = page.title,
                    text = page.text,
                    elements = page.elements.map { PageElement(number = it.number, kind = it.kind, label = it.label) },
                    hasLoginForm = page.hasLoginForm,
                )
            }
    }

    companion object {
        private val logger = LoggerFactory.getLogger(BrowserServiceAdapter::class.java)

        private fun <T> translated(action: () -> T): T =
            try {
                action()
            } catch (e: BrowserServiceException) {
                // Why a connection failed is for the log, not for the agent
                e.cause?.let { logger.warn("${e.message}: $it") }
                throw WebReadException(e.message.orEmpty())
            }
    }
}
