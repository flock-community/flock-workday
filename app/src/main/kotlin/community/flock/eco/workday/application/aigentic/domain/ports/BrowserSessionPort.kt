package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.WebLogin
import community.flock.eco.workday.application.aigentic.domain.model.WebPage

/** One open browser. Each action waits until the page is done loading and gives it; it throws a WebReadException when it cannot be done. */
interface BrowserSessionPort {
    fun open(url: String): WebPage

    fun click(element: Int): WebPage

    fun type(
        element: Int,
        text: String,
    ): WebPage

    /** Fills [login] into the login form of the page, or its one-time password into the field that asks for a code, and sends it. */
    fun logIn(login: WebLogin): WebPage
}
