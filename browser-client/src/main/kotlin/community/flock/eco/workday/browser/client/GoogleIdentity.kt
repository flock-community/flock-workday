package community.flock.eco.workday.browser.client

import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

/**
 * The identity of the service account this container runs as, as a token that Cloud Run accepts for one
 * service. The metadata server of Google Cloud gives it, so there is no key or shared secret to keep.
 */
object GoogleIdentity {
    private const val METADATA = "http://metadata.google.internal/computeMetadata/v1/instance/service-accounts/default/identity"
    private val http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()

    /** The token for the service at [audience]; null for one that is not on https, such as on localhost. */
    fun idToken(audience: String): String? {
        if (!audience.startsWith("https://")) return null
        val request =
            HttpRequest
                .newBuilder(URI("$METADATA?audience=${URLEncoder.encode(audience, Charsets.UTF_8)}"))
                .header("Metadata-Flavor", "Google")
                .timeout(Duration.ofSeconds(10))
                .build()
        val response =
            runCatching { http.send(request, HttpResponse.BodyHandlers.ofString()) }
                .getOrElse { throw BrowserServiceException("Google Cloud gave no identity for the browser service", it) }
        if (response.statusCode() != 200) {
            throw BrowserServiceException("Google Cloud gave no identity for the browser service (HTTP ${response.statusCode()})")
        }
        return response.body()
    }
}
