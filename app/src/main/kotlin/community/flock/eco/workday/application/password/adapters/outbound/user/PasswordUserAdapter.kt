package community.flock.eco.workday.application.password.adapters.outbound.user

import community.flock.eco.workday.application.password.domain.ports.UserPort
import community.flock.eco.workday.application.user.domain.services.UserService
import org.springframework.stereotype.Component

// The password slice takes the names of users from the domain service of the user slice
@Component
class PasswordUserAdapter(
    private val userService: UserService,
) : UserPort {
    override fun findNameByCode(code: String): String? = userService.findByCode(code)?.let { it.name ?: it.email }
}
