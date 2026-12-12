package community.flock.eco.workday.application.aigentic.domain.model

/**
 * What the browser agent can do in its browser. Each answers with the page as text, or with why it
 * was not done. A login is filled in by the browser itself: the agent never sees it. What a page says
 * can be kept word for word with [keepPage], so that no agent has to retype it.
 */
interface BrowserTools {
    fun open(url: String): String

    fun click(element: Int): String

    fun type(
        element: Int,
        text: String,
    ): String

    fun logIn(): String

    /**
     * Keeps the text of the page word for word, from the first place it says [from] up to and with the
     * first place after it that it says [to]; from the start or to the end of the page when it does not
     * say them.
     */
    fun keepPage(
        from: String?,
        to: String?,
    ): String
}
