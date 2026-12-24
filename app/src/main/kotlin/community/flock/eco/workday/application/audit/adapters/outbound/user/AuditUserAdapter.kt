package community.flock.eco.workday.application.audit.adapters.outbound.user

import community.flock.eco.workday.application.audit.domain.ports.UserPort
import community.flock.eco.workday.application.user.domain.services.UserService
import org.springframework.beans.factory.ObjectProvider
import org.springframework.stereotype.Component

// The audit slice takes the name of a user from the domain service of the user slice. That service
// reports its own changes to the audit slice, so it is only looked up once there is a line to add.
@Component
class AuditUserAdapter(
    private val userService: ObjectProvider<UserService>,
) : UserPort {
    override fun findNameByCode(code: String): String? = userService.getObject().findByCode(code)?.let { it.name ?: it.email }
}
