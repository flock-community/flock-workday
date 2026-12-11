package community.flock.eco.workday.application.aigentic.domain.model

/**
 * What the browser agent can do in its browser. Each answers with the page as text, or with why it
 * was not done. A login is filled in by the browser itself: the agent never sees it.
 */
interface BrowserTools {
    fun open(url: String): String

    fun click(element: Int): String

    fun type(
        element: Int,
        text: String,
    ): String

    fun logIn(): String
}
