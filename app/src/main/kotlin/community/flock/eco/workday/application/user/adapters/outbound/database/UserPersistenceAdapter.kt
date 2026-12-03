package community.flock.eco.workday.application.user.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.user.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.user.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserForm
import community.flock.eco.workday.application.user.domain.ports.UserPersistencePort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class UserPersistenceAdapter(
    private val userRepository: UserRepository,
    private val userGroupRepository: UserGroupRepository,
    private val userAccountRepository: UserAccountRepository,
) : UserPersistencePort {
    override fun findAll(): List<User> = userRepository.findAll().map { it.toDomain() }

    override fun findAllByNameOrEmail(
        name: String,
        email: String,
        pageable: Pageable,
    ): Page<User> =
        userRepository
            .findAllByNameIgnoreCaseContainingOrEmailIgnoreCaseContaining(name, email, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByCodeIn(codes: Set<String>): List<User> = userRepository.findAllByCodeIn(codes).map { it.toDomain() }

    override fun findAllByInternalIds(ids: Set<Long>): List<User> =
        if (ids.isEmpty()) emptyList() else userRepository.findAllById(ids).map { it.toDomain() }

    override fun findByCode(code: String): User? =
        userRepository
            .findByCode(code)
            .toNullable()
            ?.toDomain()

    override fun findByEmail(email: String): User? =
        userRepository
            .findByEmailIgnoreCase(email)
            .toNullable()
            ?.toDomain()

    @Transactional
    override fun create(form: UserForm): User =
        userRepository
            .save(form.toEntity())
            .toDomain()

    @Transactional
    override fun updateIfExists(
        code: String,
        form: UserForm,
    ): User? =
        userRepository
            .findByCode(code)
            .toNullable()
            ?.let { userRepository.save(form.toEntity(it)) }
            ?.toDomain()

    @Transactional
    override fun deleteByCode(code: String) {
        userRepository.findByCode(code).toNullable()?.let { user ->
            userGroupRepository
                .findAllByUsersContains(user)
                .map { group ->
                    group.copy(
                        users =
                            group.users
                                .filter { it.code != code }
                                .toMutableSet(),
                    )
                }.let { userGroupRepository.saveAll(it) }
            userAccountRepository.deleteByUserCode(code)
            userRepository.deleteByCode(code)
        }
    }
}
