package community.flock.eco.workday.application.user.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.user.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.user.domain.model.UserGroup
import community.flock.eco.workday.application.user.domain.ports.UserGroupPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserGroup as UserGroupEntity

@Component
class UserGroupPersistenceAdapter(
    private val userRepository: UserRepository,
    private val userGroupRepository: UserGroupRepository,
    private val entityManager: EntityManager,
) : UserGroupPersistencePort {
    override fun findAllByName(
        name: String,
        pageable: Pageable,
    ): Page<UserGroup> =
        userGroupRepository
            .findAllByNameIgnoreCaseContaining(name, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findByCode(code: String): UserGroup? =
        userGroupRepository
            .findByCode(code)
            .toNullable()
            ?.toDomain()

    // It joins the transaction of the caller; without one there is nothing to hold the lock
    @Transactional
    override fun findByCodeForUpdate(code: String): UserGroup? =
        userGroupRepository
            .findByCode(code)
            .toNullable()
            ?.let(entityManager::locked)
            ?.toDomain()

    // It joins the transaction of the caller; without one there is nothing to hold the lock
    @Transactional
    override fun findAllByUserCodeForUpdate(userCode: String): List<UserGroup> =
        userRepository
            .findByCode(userCode)
            .toNullable()
            ?.let(userGroupRepository::findAllByUsersContains)
            ?.map { entityManager.locked(it).toDomain() }
            .orEmpty()

    @Transactional
    override fun create(
        name: String,
        userCodes: Set<String>,
    ): UserGroup =
        userGroupRepository
            .save(UserGroupEntity(name = name, users = userCodes.toUsers()))
            .toDomain()

    @Transactional
    override fun updateIfExists(
        code: String,
        name: String,
        userCodes: Set<String>?,
    ): UserGroup? =
        userGroupRepository
            .findByCode(code)
            .toNullable()
            ?.let { it.copy(name = name, users = userCodes?.toUsers() ?: it.users) }
            ?.let { userGroupRepository.save(it) }
            ?.toDomain()

    @Transactional
    override fun deleteByCode(code: String) = userGroupRepository.deleteByCode(code)

    private fun Set<String>.toUsers() =
        userRepository
            .findAllByCodeIn(this)
            .toMutableSet()
}
