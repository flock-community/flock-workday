package community.flock.eco.workday.application.user.adapters.inbound.security

import community.flock.eco.workday.application.common.domain.model.ApiLogin
import community.flock.eco.workday.application.user.domain.services.UserLoginService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

/**
 * A program has no session: it logs in again with every request, by an API key or an access token.
 * As a filter without an order it comes after the security filter chain, which did the login.
 */
@Component
class ApiLoginFilter(
    private val userLoginService: UserLoginService,
) : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        SecurityContextHolder
            .getContext()
            .authentication
            ?.takeIf { it is ApiLogin || it.principal is ApiLogin }
            ?.let { userLoginService.loggedIn(it.name) }
        filterChain.doFilter(request, response)
    }
}
