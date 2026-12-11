package community.flock.eco.workday.application.aigentic.domain.model

import java.net.URI

/** What the agents may know of an address of a website. */
object WebAddress {
    private val IP_ADDRESS = Regex("^[0-9.]+$")
    private val PRIVATE_SUFFIXES = listOf(".internal", ".local", ".localhost", ".run.app", ".svc.cluster.local")
    private val SECRET_PARAMETERS =
        Regex(
            "^(sid|session|sessionid|token|access_token|id_token|refresh_token|code|otp|password|pw|key|apikey|signature|sig)$",
            RegexOption.IGNORE_CASE,
        )

    /** The host of [url] in lower case, or null when it has none. */
    fun hostOf(url: String): String? =
        runCatching { URI(url.trim()).host }
            .getOrNull()
            ?.lowercase()
            ?.takeIf { it.isNotEmpty() }

    /**
     * Whether an agent may open [url]: an https address of a public host. Not an IP address, a
     * host of the internal network or of Cloud Run, a port other than 443 or a username in the address.
     */
    fun isPublicHttps(url: String): Boolean {
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false
        return uri.scheme.equals("https", ignoreCase = true) &&
            uri.userInfo == null &&
            (uri.port == -1 || uri.port == 443) &&
            host.contains('.') &&
            !IP_ADDRESS.matches(host) &&
            !host.startsWith("[") &&
            PRIVATE_SUFFIXES.none { host == it.removePrefix(".") || host.endsWith(it) }
    }

    /** [url] with the values of parameters that can hold a session or a secret (such as sid of Salesforce) left out. */
    fun redacted(url: String): String {
        val query = url.substringAfter('?', "").substringBefore('#')
        if (query.isEmpty()) return url
        val redacted =
            query.split('&').joinToString("&") { parameter ->
                val name = parameter.substringBefore('=')
                if (parameter.contains('=') && SECRET_PARAMETERS.matches(name)) "$name=***" else parameter
            }
        return url.replace(query, redacted)
    }
}
