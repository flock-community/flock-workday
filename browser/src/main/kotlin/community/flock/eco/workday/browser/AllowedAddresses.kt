package community.flock.eco.workday.browser

import java.net.URI

/**
 * What one session may request. Its pages, and the data its pages fetch or send, come from [hosts] and
 * nowhere else. A page also needs its static parts, often from a content delivery network: scripts, styles,
 * images, fonts and media may be read, not sent to, from other public hosts. [isPublic] is what may be
 * requested at all.
 */
class AllowedAddresses(
    hosts: List<String>,
    private val isPublic: (String) -> Boolean = ::isPublicHttps,
) {
    val hosts: Set<String> = hosts.map { it.trim().lowercase() }.toSet()

    /** Whether the browser may open [url] as a page, or exchange data with it. */
    fun allows(url: String): Boolean = isPublic(url) && hostOf(url) in hosts

    /** Whether a page may request [url] with [method] for [resourceType], as Playwright names it (document, xhr, image). */
    fun allows(
        url: String,
        method: String,
        resourceType: String,
    ): Boolean = allows(url) || (isPublic(url) && method == "GET" && resourceType in STATIC_PARTS)

    companion object {
        private val STATIC_PARTS = setOf("script", "stylesheet", "image", "font", "media")
        private val IP_ADDRESS = Regex("^[0-9.]+$")
        private val PRIVATE_SUFFIXES = listOf(".internal", ".local", ".localhost", ".run.app", ".svc.cluster.local")

        fun hostOf(url: String): String? = runCatching { URI(url.substringBefore('?').substringBefore('#')).host?.lowercase() }.getOrNull()

        /**
         * An https address of a public host: not an IP address, a host of the internal network (such as the
         * metadata server of Google Cloud) or of Cloud Run, another port or a username in the address. Workday
         * checks this too; the service does not count on it.
         */
        fun isPublicHttps(url: String): Boolean {
            // Only what comes before the query: a static part can have characters in its query that URI refuses
            val uri = runCatching { URI(url.substringBefore('?').substringBefore('#')) }.getOrNull() ?: return false
            val host = uri.host?.lowercase() ?: return false
            return uri.scheme.lowercase() in setOf("https", "wss") &&
                uri.userInfo == null &&
                (uri.port == -1 || uri.port == 443) &&
                host.contains('.') &&
                !IP_ADDRESS.matches(host) &&
                !host.startsWith("[") &&
                PRIVATE_SUFFIXES.none { host == it.removePrefix(".") || host.endsWith(it) }
        }
    }
}
