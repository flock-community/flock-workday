package community.flock.eco.workday.browser.client

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * What Workday asks the browser service over the one connection of a session, as JSON. The first message
 * is [Start], and only the first: what a session may open is fixed before it opens anything. Every request
 * gets one [BrowserResponse], in order.
 */
@Serializable
sealed interface BrowserRequest {
    /** Starts a browser that opens pages of [allowedHosts] only. The hosts cannot be changed afterwards. */
    @Serializable
    @SerialName("start")
    data class Start(
        val allowedHosts: List<String>,
    ) : BrowserRequest

    @Serializable
    @SerialName("open")
    data class Open(
        val url: String,
    ) : BrowserRequest

    @Serializable
    @SerialName("click")
    data class Click(
        val element: Int,
    ) : BrowserRequest

    @Serializable
    @SerialName("type")
    data class Type(
        val element: Int,
        val text: String,
    ) : BrowserRequest

    /** Fills the login into the login form of the page. It is not kept. */
    @Serializable
    @SerialName("logIn")
    data class LogIn(
        val username: String,
        val password: String,
        val otp: String? = null,
    ) : BrowserRequest {
        // Holds a password, so it stays out of logs and error messages
        override fun toString(): String = "LogIn(username=$username)"
    }
}

@Serializable
sealed interface BrowserResponse {
    /** The browser is open. */
    @Serializable
    @SerialName("started")
    data object Started : BrowserResponse

    /** The page after the action. */
    @Serializable
    @SerialName("page")
    data class Page(
        val url: String,
        val title: String,
        val text: String,
        val elements: List<Element>,
        val hasLoginForm: Boolean,
    ) : BrowserResponse

    /** The action was not done, or the page may not be read; the session goes on. */
    @Serializable
    @SerialName("failed")
    data class Failed(
        val reason: String,
    ) : BrowserResponse
}

/** An element of a page that can be clicked or typed in. */
@Serializable
data class Element(
    val number: Int,
    val kind: String,
    val label: String,
)

/** The JSON of the messages. */
object BrowserJson {
    private val json = Json { ignoreUnknownKeys = true }

    fun write(request: BrowserRequest): String = json.encodeToString(BrowserRequest.serializer(), request)

    fun write(response: BrowserResponse): String = json.encodeToString(BrowserResponse.serializer(), response)

    fun readRequest(text: String): BrowserRequest = json.decodeFromString(BrowserRequest.serializer(), text)

    fun readResponse(text: String): BrowserResponse = json.decodeFromString(BrowserResponse.serializer(), text)
}
