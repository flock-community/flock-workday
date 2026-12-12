package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.LinkReader
import community.flock.eco.workday.application.aigentic.domain.model.WebAddress

/**
 * What an agent may read behind the links of an email it works on. Anyone can send an email, so a
 * link is only opened when it is an https address of a public host, and at most [MAX_READS] links
 * per email. The browser agent reads each one: it logs in where it has a login for the website.
 * What cannot be read is told to the agent, which then goes on with what the email says.
 */
class WebSourceService(
    private val browser: BrowserService,
) {
    /** A reader for one email: it opens at most [MAX_READS] links. */
    fun reader(): LinkReader {
        var reads = 0
        return LinkReader { url ->
            val link = url.trim()
            when {
                !WebAddress.isPublicHttps(link) -> "Not read: only https links to public websites are opened"
                reads >= MAX_READS -> "Not read: at most $MAX_READS links are opened for one email"
                else -> {
                    reads++
                    browser.browse(link, GOAL).take(MAX_LENGTH)
                }
            }
        }
    }

    companion object {
        const val MAX_READS = 5
        const val MAX_LENGTH = 30_000
        const val GOAL =
            "Find the details of the assignment, request or vacancy: the description of the work and of the person asked for, " +
                "the requirements, the dates, the hours per week, the rate or salary scale, the location, the request number " +
                "and the deadline to offer candidates. Open the full description when there is a link or button that shows it, " +
                "such as 'Meer details', 'See more details' or 'Volledig document tonen'."
    }
}
