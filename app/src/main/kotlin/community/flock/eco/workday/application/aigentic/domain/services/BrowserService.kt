package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AigenticAgent
import community.flock.eco.workday.application.aigentic.domain.model.BrowserTools
import community.flock.eco.workday.application.aigentic.domain.model.WebAddress
import community.flock.eco.workday.application.aigentic.domain.model.WebPage
import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserAgentPort
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserPort
import community.flock.eco.workday.application.aigentic.domain.ports.BrowserSessionPort
import community.flock.eco.workday.application.aigentic.domain.ports.PasswordPort

/**
 * The browser agent: opens a link in a browser and reads what [browse] is asked, for another agent.
 * It is held to the website of the link: it opens no page of another host, and the browser does not
 * go there either. It only looks: what would offer, send, accept or change something is not clicked,
 * and it does at most [MAX_ACTIONS] things. It logs in with the login the password manager grants the
 * browser agent for the host of the page, which the browser fills in: the agent never sees it.
 */
class BrowserService(
    private val browser: BrowserPort,
    private val agent: BrowserAgentPort,
    private val passwords: PasswordPort,
) {
    /** What the agent found at [url] for [goal], or why it could not read it. */
    fun browse(
        url: String,
        goal: String,
    ): String {
        val host = WebAddress.hostOf(url)
        if (host == null || !WebAddress.isPublicHttps(url)) return "Not read: only https links to public websites are opened"
        return try {
            browser.session(host) { session -> agent.browse(url, goal, HostBoundTools(session, host)) }
        } catch (e: WebReadException) {
            "Could not read $url: ${e.message}"
        }
    }

    private inner class HostBoundTools(
        private val session: BrowserSessionPort,
        private val host: String,
    ) : BrowserTools {
        private var actions = 0
        private var page: WebPage? = null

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
                val login = current?.let { passwords.loginFor(AigenticAgent.BROWSER, it.url) }
                when {
                    current == null -> "Open a page first"
                    login == null ->
                        "No login for $host is granted to the browser agent (${AigenticAgent.BROWSER.key}) in the password manager"
                    else -> show(session.logIn(login))
                }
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

        /** Labels of what does more than show: it offers, sends, accepts, confirms, saves, deletes, pays, registers or logs out. */
        val CHANGES_SOMETHING =
            Regex(
                "\\b(aanbied|aanmeld|offer|submit|verzend|verstuur|send|accept|akkoord|bevestig|confirm|goedkeur|approv|afwijz|" +
                    "reject|verwijder|delete|remove|opslaan|save|betaal|pay|bestel|order|registr|uitlog|log ?out|sign ?out|afmeld|unsubscribe)",
                RegexOption.IGNORE_CASE,
            )
    }
}
