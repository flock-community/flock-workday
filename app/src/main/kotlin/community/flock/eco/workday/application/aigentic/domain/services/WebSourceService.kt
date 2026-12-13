package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.AgentTrace
import community.flock.eco.workday.application.aigentic.domain.model.KeptPage
import community.flock.eco.workday.application.aigentic.domain.model.LinkReader
import community.flock.eco.workday.application.aigentic.domain.model.WebAddress

/**
 * What an agent may read behind the links of an email it works on. Anyone can send an email, so a
 * link is only opened when it is an https address of a public host, and at most [MAX_READS] links
 * per email. The browser agent reads each one: it logs in where it has a login for the website.
 * What cannot be read is told to the agent, which then goes on with what the email says. The pages the
 * browser agent kept word for word, such as the full description of the request, are kept by the reader.
 */
class WebSourceService(
    private val browser: BrowserService,
) {
    /** A reader for one email: it opens at most [MAX_READS] links. */
    fun reader(): LinkReader =
        object : LinkReader {
            private var reads = 0
            override val keptPages = mutableListOf<KeptPage>()

            override fun read(
                url: String,
                caller: AgentTrace,
            ): String {
                val link = url.trim()
                return when {
                    !WebAddress.isPublicHttps(link) -> "Not read: only https links to public websites are opened"
                    reads >= MAX_READS -> "Not read: at most $MAX_READS links are opened for one email"
                    else -> {
                        reads++
                        val run = caller.child(AgentTrace.BROWSER_AGENT)
                        val reading = browser.browse(link, GOAL, run)
                        keptPages += reading.keptPages
                        reading.answer.take(MAX_LENGTH) +
                            reading.keptPages.joinToString("") { kept ->
                                "\n\nThe full text of ${kept.url} (${kept.text.length} characters) was kept word for word: " +
                                    "it becomes the description of the job as it is"
                            } + "\n\n(Read by ${run.agent} run ${run.runId})"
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
                "such as 'Meer details', 'See more details' or 'Volledig document tonen', and keep the page that shows the full " +
                "description with keepPage."
    }
}
