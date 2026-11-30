package community.flock.eco.workday.application.user

import community.flock.eco.workday.application.common.toNullable
import community.flock.eco.workday.domain.user.User
import community.flock.eco.workday.domain.user.UserPersistencePort
import org.springframework.stereotype.Component

@Component
class UserPersistenceAdapter(
    private val userRepository: UserRepository,
) : UserPersistencePort {
    override fun findByCode(code: String): User? =
        userRepository
            .findByCode(code)
            .toNullable()
            ?.toDomain()
}
