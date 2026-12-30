package community.flock.eco.workday.browser.client

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpTimeoutException
import java.net.http.WebSocket
import java.net.http.WebSocketHandshakeException
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.concurrent.CompletionStage
import java.util.concurrent.ExecutionException
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

/** The browser service could not be reached, or did not do what was asked. */
class BrowserServiceException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)

/**
 * The browser service at [url], such as https://workday-browser-abc.a.run.app. A session is one WebSocket:
 * Cloud Run keeps it on one container, and when it closes, however that happens, the browser is gone.
 * [idToken] gives the token by which Cloud Run knows the caller, for the address of the service; null
 * sends none, such as to a service on localhost.
 */
class BrowserClient(
    url: String,
    private val idToken: (audience: String) -> String? = { null },
) {
    private val audience = url.trim().trimEnd('/')
    private val sessions = URI(audience.replaceFirst(Regex("^http"), "ws") + SESSIONS_PATH)
    private val http = HttpClient.newBuilder().connectTimeout(START_TIMEOUT).build()

    /** Opens a browser that is held to [allowedHosts] for [block], and closes it afterwards. */
    fun <T> session(
        allowedHosts: List<String>,
        block: (Session) -> T,
    ): T {
        val session = Session()
        session.connect()
        return try {
            when (val started = session.ask(BrowserRequest.Start(allowedHosts))) {
                is BrowserResponse.Started -> block(session)
                is BrowserResponse.Failed -> throw BrowserServiceException(started.reason)
                is BrowserResponse.Page -> throw BrowserServiceException("The browser service gave an unexpected answer")
            }
        } finally {
            session.close()
        }
    }

    inner class Session internal constructor() {
        private val answers = LinkedBlockingQueue<Result<String>>()
        private lateinit var socket: WebSocket

        /** Does [request] and gives the page after it. */
        fun page(request: BrowserRequest): BrowserResponse.Page =
            when (val response = ask(request)) {
                is BrowserResponse.Page -> response
                is BrowserResponse.Failed -> throw BrowserServiceException(response.reason)
                is BrowserResponse.Started -> throw BrowserServiceException("The browser service gave an unexpected answer")
            }

        internal fun connect() {
            val builder = http.newWebSocketBuilder().connectTimeout(START_TIMEOUT)
            idToken(audience)?.let { builder.header("Authorization", "Bearer $it") }
            socket = await(builder.buildAsync(sessions, Listener()), START_TIMEOUT)
        }

        internal fun ask(request: BrowserRequest): BrowserResponse {
            await(socket.sendText(BrowserJson.write(request), true), ANSWER_TIMEOUT)
            val answer =
                answers.poll(ANSWER_TIMEOUT.toSeconds(), TimeUnit.SECONDS)
                    ?: throw BrowserServiceException("The browser service did not answer in time")
            return BrowserJson.readResponse(answer.getOrThrow())
        }

        internal fun close() {
            // abort closes the connection at once; the service closes the browser when the connection is gone
            runCatching { socket.sendClose(WebSocket.NORMAL_CLOSURE, "").get(2, TimeUnit.SECONDS) }
            socket.abort()
        }

        private inner class Listener : WebSocket.Listener {
            private val text = StringBuilder()

            override fun onText(
                webSocket: WebSocket,
                data: CharSequence,
                last: Boolean,
            ): CompletionStage<*>? {
                text.append(data)
                if (last) {
                    answers += Result.success(text.toString())
                    text.setLength(0)
                }
                webSocket.request(1)
                return null
            }

            override fun onClose(
                webSocket: WebSocket,
                statusCode: Int,
                reason: String,
            ): CompletionStage<*>? {
                answers += Result.failure(BrowserServiceException("The browser service ended the session ($statusCode)"))
                return null
            }

            override fun onError(
                webSocket: WebSocket,
                error: Throwable,
            ) {
                answers += Result.failure(BrowserServiceException("The connection to the browser service was lost", error))
            }
        }
    }

    private fun <T> await(
        future: CompletableFuture<T>,
        timeout: Duration,
    ): T =
        try {
            future.get(timeout.toSeconds(), TimeUnit.SECONDS)
        } catch (e: ExecutionException) {
            val cause = (e.cause as? CompletionException)?.cause ?: e.cause
            throw BrowserServiceException(
                when (cause) {
                    is WebSocketHandshakeException -> "The browser service refused the connection (HTTP ${cause.response.statusCode()})"
                    is HttpTimeoutException -> "The browser service did not start in time"
                    else -> "The browser service could not be reached"
                },
                cause,
            )
        } catch (e: java.util.concurrent.TimeoutException) {
            throw BrowserServiceException("The browser service did not answer in time", e)
        }

    companion object {
        const val SESSIONS_PATH = "/sessions"

        /** Cloud Run may have to start a container first. */
        private val START_TIMEOUT: Duration = Duration.ofSeconds(60)

        /** Longer than the slowest action of the browser: a login with a few redirects. */
        private val ANSWER_TIMEOUT: Duration = Duration.ofMinutes(5)
    }
}
