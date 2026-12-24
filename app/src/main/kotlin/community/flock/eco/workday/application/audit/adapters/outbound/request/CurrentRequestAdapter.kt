package community.flock.eco.workday.application.audit.adapters.outbound.request

import community.flock.eco.workday.application.audit.domain.model.AuditRoute
import community.flock.eco.workday.application.audit.domain.ports.CurrentRequestPort
import community.flock.eco.workday.application.common.domain.model.ApiLogin
import community.flock.eco.workday.application.common.domain.model.ApiLoginMethod
import community.flock.eco.workday.application.common.domain.model.McpCall
import jakarta.servlet.http.HttpServletRequest
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestAttributes
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import java.util.UUID

/** However someone logs in, the name of the authentication is the code of the user. */
@Component
class CurrentRequestAdapter : CurrentRequestPort {
    override fun id(): UUID {
        val request = RequestContextHolder.getRequestAttributes() ?: return UUID.randomUUID()
        return request.getAttribute(REQUEST_ID, RequestAttributes.SCOPE_REQUEST) as UUID?
            ?: UUID.randomUUID().also { request.setAttribute(REQUEST_ID, it, RequestAttributes.SCOPE_REQUEST) }
    }

    override fun userCode(): String? = authentication()?.name

    override fun route(): AuditRoute {
        val request = (RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes)?.request ?: return AuditRoute.SYSTEM
        return when {
            McpCall.isMarkedBy(request.getHeader(McpCall.HEADER)) -> AuditRoute.MCP
            authentication() == null -> request.routeBeforeLogin()
            else ->
                when (apiLogin()?.method) {
                    ApiLoginMethod.API_KEY -> AuditRoute.API_KEY
                    ApiLoginMethod.ACCESS_TOKEN -> AuditRoute.ACCESS_TOKEN
                    null -> AuditRoute.WEBSITE
                }
        }
    }

    override fun clientId(): String? = apiLogin()?.clientId

    /**
     * Without a login it is a task of the scheduler, a login that creates the user on the way (the
     * first request with an access token does), or a page for someone who is not logged in.
     */
    private fun HttpServletRequest.routeBeforeLogin() =
        when {
            requestURI.startsWith("/tasks/") -> AuditRoute.SYSTEM
            requestURI == "/mcp" -> AuditRoute.MCP
            getHeader("Authorization")?.startsWith("Bearer ", ignoreCase = true) == true -> AuditRoute.ACCESS_TOKEN
            else -> AuditRoute.WEBSITE
        }

    private fun apiLogin(): ApiLogin? = authentication()?.let { it as? ApiLogin ?: it.principal as? ApiLogin }

    private fun authentication(): Authentication? =
        SecurityContextHolder
            .getContext()
            .authentication
            ?.takeIf { it.isAuthenticated && it !is AnonymousAuthenticationToken }

    private companion object {
        val REQUEST_ID = "${CurrentRequestAdapter::class.java.name}.id"
    }
}
