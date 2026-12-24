package community.flock.eco.workday.application.mcp.adapters.inbound.mcp

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint

/** Answers like [delegate], and adds to a 401 where the client finds how to log in (RFC 9728). */
class McpAuthenticationEntryPoint(
    private val resource: McpResource,
    private val delegate: AuthenticationEntryPoint,
) : AuthenticationEntryPoint {
    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException,
    ) {
        delegate.commence(request, response, authException)
        if (response.status != HttpServletResponse.SC_UNAUTHORIZED) return
        val metadataUrl = resource.metadataUrl(request) ?: return
        val challenge = response.getHeader(HttpHeaders.WWW_AUTHENTICATE) ?: "Bearer"
        val separator = if (challenge.contains('=')) ", " else " "
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "$challenge${separator}resource_metadata=\"$metadataUrl\"")
    }
}
