package community.flock.eco.workday.application.google.adapters.outbound.user

import community.flock.eco.workday.application.google.domain.ports.UserPort
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.services.UserService
import org.springframework.stereotype.Component

// The google slice takes the users from the domain service of the user slice
@Component
class GoogleUserAdapter(
    private val userService: UserService,
) : UserPort {
    override fun findByCode(code: String): User? = userService.findByCode(code)
}
