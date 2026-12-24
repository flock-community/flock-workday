package community.flock.eco.workday.application.audit.adapters.outbound.request

import community.flock.eco.workday.application.audit.domain.ports.CurrentRequestPort
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestAttributes
import org.springframework.web.context.request.RequestContextHolder
import java.util.UUID

/** However someone logs in, the name of the authentication is the code of the user. */
@Component
class CurrentRequestAdapter : CurrentRequestPort {
    override fun id(): UUID {
        val request = RequestContextHolder.getRequestAttributes() ?: return UUID.randomUUID()
        return request.getAttribute(REQUEST_ID, RequestAttributes.SCOPE_REQUEST) as UUID?
            ?: UUID.randomUUID().also { request.setAttribute(REQUEST_ID, it, RequestAttributes.SCOPE_REQUEST) }
    }

    override fun userCode(): String? =
        SecurityContextHolder
            .getContext()
            .authentication
            ?.takeIf { it.isAuthenticated && it !is AnonymousAuthenticationToken }
            ?.name

    private companion object {
        val REQUEST_ID = "${CurrentRequestAdapter::class.java.name}.id"
    }
}
