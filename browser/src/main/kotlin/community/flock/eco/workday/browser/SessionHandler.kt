package community.flock.eco.workday.browser

import community.flock.eco.workday.browser.client.BrowserJson
import community.flock.eco.workday.browser.client.BrowserRequest
import community.flock.eco.workday.browser.client.BrowserResponse
import org.slf4j.LoggerFactory
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.handler.TextWebSocketHandler
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/**
 * One WebSocket is one browser. The first message says which hosts it may open; from then on every request
 * is held to them. When the connection closes, the browser does too. [start] opens a browser for the hosts.
 */
class SessionHandler(
    private val start: (hosts: List<String>) -> BrowserSession,
) : TextWebSocketHandler() {
    private val connections = ConcurrentHashMap<String, Connection>()

    override fun afterConnectionEstablished(session: WebSocketSession) {
        connections[session.id] = Connection(session)
    }

    override fun handleTextMessage(
        session: WebSocketSession,
        message: TextMessage,
    ) {
        connections[session.id]?.handle(message.payload)
    }

    override fun afterConnectionClosed(
        session: WebSocketSession,
        status: CloseStatus,
    ) {
        connections.remove(session.id)?.close()
    }

    private inner class Connection(
        private val socket: WebSocketSession,
    ) {
        // Playwright is bound to the thread that started it, so a browser has a thread of its own
        private val thread = Executors.newSingleThreadExecutor(Thread.ofPlatform().name("browser-${socket.id}").factory())
        private var browser: BrowserSession? = null

        fun handle(message: String) {
            thread.execute {
                val response =
                    try {
                        answer(BrowserJson.readRequest(message))
                    } catch (e: BrowserException) {
                        BrowserResponse.Failed(e.message)
                    } catch (e: Exception) {
                        // Only the kind of error: the message can quote the request, which can hold a password
                        logger.error("A request failed with ${e.javaClass.name}")
                        BrowserResponse.Failed("The browser service could not do this")
                    }
                runCatching { socket.sendMessage(TextMessage(BrowserJson.write(response))) }
                    .onFailure { logger.info("The connection closed before the answer was sent") }
            }
        }

        private fun answer(request: BrowserRequest): BrowserResponse {
            val open = browser
            return when {
                request is BrowserRequest.Start -> {
                    if (open != null) throw BrowserException("The session is started already: what it may open cannot be changed")
                    if (request.allowedHosts.isEmpty()) throw BrowserException("A session needs a host it may open")
                    browser = start(request.allowedHosts)
                    logger.info("Started a session for ${request.allowedHosts}")
                    BrowserResponse.Started
                }
                open == null -> throw BrowserException("The session is not started: say first which hosts it may open")
                request is BrowserRequest.Open -> open.open(request.url)
                request is BrowserRequest.Click -> open.click(request.element)
                request is BrowserRequest.Type -> open.type(request.element, request.text)
                request is BrowserRequest.LogIn -> open.logIn(request)
                else -> throw BrowserException("The browser service does not know this request")
            }
        }

        fun close() {
            thread.execute { runCatching { browser?.close() } }
            thread.shutdown()
        }
    }

    companion object {
        private val logger = LoggerFactory.getLogger(SessionHandler::class.java)
    }
}
