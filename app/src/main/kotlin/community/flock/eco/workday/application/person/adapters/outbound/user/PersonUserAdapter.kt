package community.flock.eco.workday.application.person.adapters.outbound.user

import community.flock.eco.workday.application.person.domain.model.PersonUser
import community.flock.eco.workday.application.person.domain.ports.UserPort
import community.flock.eco.workday.application.user.domain.services.UserService
import org.springframework.stereotype.Component

// The person slice takes the users from the domain service of the user slice
@Component
class PersonUserAdapter(
    private val userService: UserService,
) : UserPort {
    override fun findByCode(code: String): PersonUser? = userService.findByCode(code)?.toPersonUser()

    override fun findAllByInternalIds(ids: Set<Long>): List<PersonUser> = userService.findAllByInternalIds(ids).map { it.toPersonUser() }
}
