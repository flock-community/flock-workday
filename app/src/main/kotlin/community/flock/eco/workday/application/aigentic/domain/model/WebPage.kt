package community.flock.eco.workday.application.aigentic.domain.model

/**
 * A page as the browser agent sees it: its address, its text and the elements it can click or type
 * in, by number. Input fields are named by their label, never by what is filled in.
 */
data class WebPage(
    val url: String,
    val title: String,
    val text: String,
    val elements: List<PageElement>,
    val hasLoginForm: Boolean,
) {
    fun element(number: Int): PageElement? = elements.find { it.number == number }

    /** The page as text for the agent. */
    fun describe(): String =
        buildString {
            appendLine("Page: ${WebAddress.redacted(url)}")
            appendLine("Title: $title")
            if (hasLoginForm) {
                appendLine(
                    "This page has a login form: call logIn to log in with the password manager's login for this website",
                )
            }
            appendLine()
            appendLine(text.take(MAX_TEXT_LENGTH))
            if (text.length > MAX_TEXT_LENGTH) appendLine("(the rest of the text is left out)")
            appendLine()
            appendLine("Elements you can click or type in:")
            elements.forEach { appendLine("[${it.number}] ${it.kind} \"${it.label}\"") }
        }

    companion object {
        const val MAX_TEXT_LENGTH = 30_000
    }
}

/** An element of a page the browser agent can click or type in. [kind] is link, button, select, textarea or input with its type. */
data class PageElement(
    val number: Int,
    val kind: String,
    val label: String,
) {
    val isPasswordField: Boolean get() = kind == "input password"

    val isTextField: Boolean get() = kind == "textarea" || kind in TEXT_INPUTS

    companion object {
        private val TEXT_INPUTS = setOf("input text", "input search", "input email", "input number", "input tel", "input date")
    }
}
