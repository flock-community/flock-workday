package community.flock.eco.workday.application.aigentic.adapters.outbound.browser

import com.google.auth.oauth2.GoogleCredentials
import com.google.auth.oauth2.IdTokenCredentials
import com.google.auth.oauth2.IdTokenProvider
import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import community.flock.eco.workday.application.config.properties.InboxProperties
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

/**
 * The browser service: headless Chromium in browserless (https://docs.browserless.io), which runs
 * a Puppeteer script of resources/aigentic/browser with a context and gives what it returns.
 * The service is reached at flock.eco.workday.inbox.browser-url, with its token when it has one,
 * and with a Google ID token when it runs on Cloud Run behind IAM (browser-google-auth).
 */
class BrowserlessClient(
    private val properties: InboxProperties,
) {
    private val http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()

    private val baseUrl get() = properties.browserUrl.trim().trimEnd('/')

    private val idTokens by lazy {
        IdTokenCredentials
            .newBuilder()
            .setIdTokenProvider(GoogleCredentials.getApplicationDefault() as IdTokenProvider)
            .setTargetAudience(baseUrl)
            .build()
    }

    /** Runs the script [script] (a file in resources/aigentic/browser) with [context] and gives the JSON it answers. */
    fun run(
        script: String,
        context: JsonObject,
    ): JsonObject {
        if (baseUrl.isEmpty()) throw WebReadException("The browser service is not set up (flock.eco.workday.inbox.browser-url)")
        val token =
            properties.browserToken
                .trim()
                .takeIf { it.isNotEmpty() }
                ?.let { "?token=" + URLEncoder.encode(it, Charsets.UTF_8) }
        val body =
            buildJsonObject {
                put("code", code(script))
                put("context", context)
            }
        val request =
            HttpRequest
                .newBuilder(URI.create("$baseUrl/function${token.orEmpty()}"))
                .timeout(Duration.ofSeconds(150))
                .header("Content-Type", "application/json")
                .apply { if (properties.browserGoogleAuth) header("Authorization", "Bearer ${idToken()}") }
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        // The answer can hold what a page says, but never the context, so it may go into the message; the status is enough
        if (response.statusCode() !in 200..299) throw WebReadException("The browser service answered ${response.statusCode()}")
        return Json.parseToJsonElement(response.body()).jsonObject
    }

    private fun idToken(): String =
        idTokens.run {
            refreshIfExpired()
            idToken.tokenValue
        }

    private fun code(script: String): String =
        checkNotNull(javaClass.getResource("/aigentic/browser/$script")) { "There is no browser script $script" }.readText()
}
