package community.flock.eco.workday.browser

import community.flock.eco.workday.browser.client.BrowserRequest
import community.flock.eco.workday.browser.client.BrowserResponse

/** One open browser. Each action waits until the page is done loading and gives it, or throws a [BrowserException]. */
interface BrowserSession : AutoCloseable {
    fun open(url: String): BrowserResponse.Page

    fun click(element: Int): BrowserResponse.Page

    fun type(
        element: Int,
        text: String,
    ): BrowserResponse.Page

    /** Fills [login] into the login form of the page, or its one-time password into the field that asks for a code, and sends it. */
    fun logIn(login: BrowserRequest.LogIn): BrowserResponse.Page
}

/** Why an action was not done; Workday tells it to the agent. */
class BrowserException(
    override val message: String,
) : RuntimeException(message)
