package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.BrowserTools
import community.flock.eco.workday.application.aigentic.domain.model.KeptPage
import community.flock.eco.workday.application.aigentic.domain.model.WebAddress
import community.flock.eco.workday.application.aigentic.domain.model.WebPage
import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import community.flock.eco.workday.application.aigentic.domain.model.WebReading
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserAgentPort
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserPort
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserSessionPort
import community.flock.eco.workday.application.aigentic.domain.ports.PasswordPort

/**
 * The browser agent: opens a link in a browser and reads what [browse] is asked, for another agent.
 * It is held to the website of the link: it opens no page of another host, and the browser does not
 * go there either. It only looks: what would offer, send, accept or change something is not clicked,
 * and it does at most [MAX_ACTIONS] things. It logs in with the login the password manager has for the
 * host of the page, which the browser fills in: the agent never sees it. The pages it keeps are copied
 * word for word, so that what a page says reaches the job as it is, not as an agent retells it.
 */
class BrowserService(
    private val browser: BrowserPort,
    private val agent: BrowserAgentPort,
    private val passwords: PasswordPort,
) {
    /** What the agent found at [url] for [goal] in a run with [trace], and the pages it kept, or why it could not read it. */
    fun browse(
        url: String,
        goal: String,
        trace: AgentTrace,
    ): WebReading {
        val host = WebAddress.hostOf(url)
        if (host == null || !WebAddress.isPublicHttps(url)) return WebReading("Not read: only https links to public websites are opened")
        return try {
            browser.session(host) { session ->
                val tools = HostBoundTools(session, host)
                WebReading(agent.browse(url, goal, tools, trace), tools.kept.toList())
            }
        } catch (e: WebReadException) {
            WebReading("Could not read $url: ${e.message}")
        }
    }

    private inner class HostBoundTools(
        private val session: BrowserSessionPort,
        private val host: String,
    ) : BrowserTools {
        private var actions = 0
        private var page: WebPage? = null
        val kept = mutableListOf<KeptPage>()

        override fun open(url: String): String =
            act {
                if (WebAddress.hostOf(url) != host || !WebAddress.isPublicHttps(url)) {
                    "Not opened: you can only open https pages of $host, the website of the link you were given"
                } else {
                    show(session.open(url))
                }
            }

        override fun click(element: Int): String =
            act {
                val target = page?.element(element)
                when {
                    target == null -> "There is no element $element on this page"
                    CHANGES_SOMETHING.containsMatchIn(target.label) ->
                        "Not clicked: \"${target.label}\" could offer, send, accept or change something, and you only look"
                    else -> show(session.click(element))
                }
            }

        override fun type(
            element: Int,
            text: String,
        ): String =
            act {
                val target = page?.element(element)
                when {
                    target == null -> "There is no element $element on this page"
                    target.isPasswordField -> "Not typed: a login is filled in with logIn"
                    !target.isTextField -> "Not typed: element $element is not a text field"
                    else -> show(session.type(element, text))
                }
            }

        override fun logIn(): String =
            act {
                val current = page
                val login = current?.let { passwords.loginFor(it.url) }
                when {
                    current == null -> "Open a page first"
                    login == null ->
                        "The password manager has no login for $host"
                    else -> show(session.logIn(login))
                }
            }

        override fun keepPage(
            from: String?,
            to: String?,
        ): String {
            val current = page ?: return "Open a page first"
            if (kept.size >= MAX_KEPT_PAGES) return "Not kept: you kept $MAX_KEPT_PAGES pages already"
            val text = current.text.between(from, to).trim()
            if (text.isEmpty()) return "Not kept: this page has no text"
            kept += KeptPage(url = WebAddress.redacted(current.url), title = current.title, text = text)
            return "Kept ${text.length} characters of this page, from \"${text.take(60)}\" to \"${text.takeLast(60)}\""
        }

        private fun act(action: () -> String): String =
            if (++actions > MAX_ACTIONS) {
                "Stop: you did $MAX_ACTIONS things already. Finish with what you found"
            } else {
                try {
                    action()
                } catch (e: WebReadException) {
                    "That did not work: ${e.message}"
                }
            }

        private fun show(next: WebPage): String {
            page = next
            return next.describe()
        }
    }

    companion object {
        const val MAX_ACTIONS = 15
        const val MAX_KEPT_PAGES = 3

        /**
         * The text from [from] up to and with [to]; from the start or to the end when it does not have them.
         * The words are found whatever the case and the white space between them: an agent copies a line break as a space.
         */
        fun String.between(
            from: String?,
            to: String?,
        ): String {
            val start = rangeOf(from, 0)?.first ?: 0
            val end = rangeOf(to, start)?.let { it.last + 1 } ?: length
            return substring(start, end)
        }

        private fun String.rangeOf(
            words: String?,
            startIndex: Int,
        ): IntRange? {
            val parts = words?.split(WHITE_SPACE)?.filter { it.isNotEmpty() }.orEmpty()
            if (parts.isEmpty()) return null
            return Regex(parts.joinToString("\\s+") { Regex.escape(it) }, RegexOption.IGNORE_CASE).find(this, startIndex)?.range
        }

        private val WHITE_SPACE = Regex("\\s+")

        /** Labels of what does more than show: it offers, sends, accepts, confirms, saves, deletes, pays, registers or logs out. */
        val CHANGES_SOMETHING =
            Regex(
                "\\b(aanbied|aanmeld|offer|submit|verzend|verstuur|send|accept|akkoord|bevestig|confirm|goedkeur|approv|afwijz|" +
                    "reject|verwijder|delete|remove|opslaan|save|betaal|pay|bestel|order|registr|uitlog|log ?out|sign ?out|afmeld|unsubscribe)",
                RegexOption.IGNORE_CASE,
            )
    }
}
