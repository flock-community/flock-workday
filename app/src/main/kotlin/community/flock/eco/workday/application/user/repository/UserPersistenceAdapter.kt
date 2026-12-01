package community.flock.eco.workday.application.user.repository

import community.flock.eco.workday.application.common.util.toNullable
import community.flock.eco.workday.application.user.domain.User
import community.flock.eco.workday.application.user.domain.UserPersistencePort
import community.flock.eco.workday.application.user.mapper.toDomain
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
