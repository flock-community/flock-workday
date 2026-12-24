package community.flock.eco.workday.application.audit.adapters.outbound.request

import community.flock.eco.workday.application.audit.domain.model.AuditRoute
import community.flock.eco.workday.application.common.domain.model.McpCall
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.authentication.TestingAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import kotlin.test.assertEquals

/** The routes of a login with an API key or an access token are in McpServerTest, over HTTP. */
class CurrentRequestAdapterTest {
    private val session = TestingAuthenticationToken("user-code", null, "ANY")
    private val anonymous = AnonymousAuthenticationToken("key", "anonymous", listOf(SimpleGrantedAuthority("ANONYMOUS")))

    @AfterEach
    fun reset() {
        SecurityContextHolder.clearContext()
        RequestContextHolder.resetRequestAttributes()
    }

    @Test
    fun `work outside a request is of the system`() {
        assertEquals(AuditRoute.SYSTEM, CurrentRequestAdapter().route())
    }

    @Test
    fun `a session is of the website, also when it claims to be an MCP call`() {
        assertEquals(AuditRoute.WEBSITE, routeOf("/api/jobs", session))
        assertEquals(AuditRoute.WEBSITE, routeOf("/api/jobs", session, McpCall.HEADER to "true"))
        assertEquals(AuditRoute.MCP, routeOf("/api/jobs", session, McpCall.HEADER to McpCall.mark))
    }

    @Test
    fun `without a login the request itself tells the route`() {
        listOf(null, anonymous).forEach { login ->
            assertEquals(AuditRoute.SYSTEM, routeOf("/tasks/inbox/sync", login))
            assertEquals(AuditRoute.WEBSITE, routeOf("/login", login))
            // A first login creates the user while the token is still being checked
            assertEquals(AuditRoute.MCP, routeOf("/mcp", login, "Authorization" to "Bearer x"))
            assertEquals(AuditRoute.ACCESS_TOKEN, routeOf("/api/jobs", login, "Authorization" to "Bearer x"))
        }
    }

    private fun routeOf(
        uri: String,
        login: Authentication?,
        vararg headers: Pair<String, String>,
    ): AuditRoute {
        val request = MockHttpServletRequest("POST", uri).apply { headers.forEach { (name, value) -> addHeader(name, value) } }
        RequestContextHolder.setRequestAttributes(ServletRequestAttributes(request))
        SecurityContextHolder.getContext().authentication = login
        return CurrentRequestAdapter().route()
    }
}
