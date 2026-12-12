package community.flock.eco.workday.application.aigentic.domain.model

/**
 * The text of a page that the browser agent kept because it holds what it was asked, such as the full
 * description of a request. It is copied from the page by the browser, word for word: no agent retypes
 * or shortens it. [url] has no session in it.
 */
data class KeptPage(
    val url: String,
    val title: String,
    val text: String,
)

/** What the browser agent found for a goal: its [answer], and the pages it kept word for word. */
data class WebReading(
    val answer: String,
    val keptPages: List<KeptPage> = emptyList(),
)
