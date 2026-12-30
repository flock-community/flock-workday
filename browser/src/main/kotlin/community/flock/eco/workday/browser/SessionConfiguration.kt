package community.flock.eco.workday.browser

import community.flock.eco.workday.browser.client.BrowserClient
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.socket.config.annotation.EnableWebSocket
import org.springframework.web.socket.config.annotation.WebSocketConfigurer
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean

@Configuration
@EnableWebSocket
class SessionConfiguration(
    private val properties: BrowserProperties,
) : WebSocketConfigurer {
    // Without setAllowedOrigins, a web page of another origin cannot open a session
    override fun registerWebSocketHandlers(registry: WebSocketHandlerRegistry) {
        registry.addHandler(
            SessionHandler { hosts ->
                ChromeSession.start(properties.executable, AllowedAddresses(hosts))
            },
            BrowserClient.SESSIONS_PATH,
        )
    }

    @Bean
    fun webSocketContainer() =
        ServletServerContainerFactoryBean().apply {
            setMaxTextMessageBufferSize(64 * 1024)
            // An agent that thinks this long is gone
            setMaxSessionIdleTimeout(5 * 60 * 1000L)
        }
}
