package community.flock.eco.workday.application.user.adapters.inbound.security

import community.flock.eco.workday.application.user.domain.services.UserLoginService
import org.springframework.context.event.EventListener
import org.springframework.security.authentication.event.InteractiveAuthenticationSuccessEvent
import org.springframework.stereotype.Component

/** Someone logged in on the website, by whichever login method: the start of a session. */
@Component
class UserLoginListener(
    private val userLoginService: UserLoginService,
) {
    @EventListener
    fun handle(event: InteractiveAuthenticationSuccessEvent) = userLoginService.loggedIn(event.authentication.name)
}
