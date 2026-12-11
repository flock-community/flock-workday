package community.flock.eco.workday.application.aigentic.adapters.outbound.browser

import community.flock.eco.workday.application.aigentic.domain.model.WebLogin
import community.flock.eco.workday.application.aigentic.domain.model.WebReadException
import community.flock.eco.workday.application.aigentic.domain.ports.StedinVmsPort
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/** Logs into the Stedin VMS in the browser service and reads a request page (resources/aigentic/browser/stedin-vms-request.mjs). */
class BrowserlessStedinVmsAdapter(
    private val browser: BrowserlessClient,
) : StedinVmsPort {
    override fun readRequest(
        url: String,
        login: WebLogin,
    ): String {
        val answer =
            browser.run(
                "stedin-vms-request.mjs",
                buildJsonObject {
                    put("loginUrl", LOGIN_URL)
                    put("url", url)
                    put("username", login.username)
                    put("password", login.password)
                    login.otp?.let { put("otp", it) }
                },
            )
        val message = answer["message"]?.jsonPrimitive?.content.orEmpty()
        return when (val status = answer["status"]?.jsonPrimitive?.content) {
            "OK" -> "${answer["title"]?.jsonPrimitive?.content.orEmpty()}\n\n${answer["text"]?.jsonPrimitive?.content.orEmpty()}".trim()
            "LOGIN_FAILED" -> throw WebReadException("The Stedin VMS did not accept the login: $message")
            "VERIFICATION_REQUIRED" ->
                throw WebReadException(
                    "The Stedin VMS asks to verify the login, and the password entry has no two-factor authentication " +
                        "the agent can use. The VMS says: $message",
                )
            "VERIFICATION_FAILED" -> throw WebReadException("The Stedin VMS did not accept the one-time password: $message")
            else -> throw WebReadException("The browser service gave an unknown answer: $status")
        }
    }

    companion object {
        const val LOGIN_URL = "https://stedin-vms.my.site.com/vms/login"
    }
}
