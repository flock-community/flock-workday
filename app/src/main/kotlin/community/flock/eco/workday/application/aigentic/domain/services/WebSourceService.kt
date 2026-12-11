package community.flock.eco.workday.application.aigentic.domain.services

import community.flock.eco.workday.application.aigentic.domain.model.LinkReader
import community.flock.eco.workday.application.aigentic.domain.ports.WebPagePort
import java.net.URI

/**
 * What an agent may read on the web, for an email it works on. The links come from the email,
 * which anyone can send, so a link is only opened when it is an https address of a public
 * host, and only [MAX_READS] links per email. A link to the Stedin VMS goes to the Stedin
 * agent, which logs in; any other page is read without a login. What cannot be read is
 * told to the agent, which then goes on with what the email says.
 */
class WebSourceService(
    private val pages: WebPagePort,
    private val stedin: StedinRequestService,
) {
    /** A reader for one email: it opens at most [MAX_READS] links. */
    fun reader(): LinkReader {
        var reads = 0
        return LinkReader { url ->
            val link = url.trim()
            when {
                !isPublicHttps(link) -> "Not read: only https links to public websites are opened"
                reads >= MAX_READS -> "Not read: at most $MAX_READS links are opened for one email"
                else -> {
                    reads++
                    try {
                        val text = if (StedinRequestService.isStedinVms(link)) stedin.read(link).toText() else pages.read(link)
                        text.take(MAX_LENGTH)
                    } catch (e: RuntimeException) {
                        "Could not read $link: ${e.message ?: e::class.simpleName}"
                    }
                }
            }
        }
    }

    private fun isPublicHttps(url: String): Boolean {
        val uri = runCatching { URI(url) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false
        return uri.scheme.equals("https", ignoreCase = true) &&
            uri.userInfo == null &&
            (uri.port == -1 || uri.port == 443) &&
            host.contains('.') &&
            !IP_ADDRESS.matches(host) &&
            !host.startsWith("[") &&
            PRIVATE_SUFFIXES.none { host == it.removePrefix(".") || host.endsWith(it) }
    }

    companion object {
        const val MAX_READS = 5
        const val MAX_LENGTH = 20_000
        private val IP_ADDRESS = Regex("^[0-9.]+$")
        private val PRIVATE_SUFFIXES = listOf(".internal", ".local", ".localhost", ".run.app", ".svc.cluster.local")
    }
}
