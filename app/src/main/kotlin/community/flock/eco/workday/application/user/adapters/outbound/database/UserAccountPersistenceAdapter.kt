package community.flock.eco.workday.application.user.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.user.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.user.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.user.adapters.outbound.database.mappers.withUser
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserAccount
import community.flock.eco.workday.application.user.domain.model.UserAccountForm
import community.flock.eco.workday.application.user.domain.model.UserAccountKey
import community.flock.eco.workday.application.user.domain.model.UserAccountOauth
import community.flock.eco.workday.application.user.domain.model.UserAccountOauthForm
import community.flock.eco.workday.application.user.domain.model.UserAccountOauthProvider
import community.flock.eco.workday.application.user.domain.model.UserAccountPassword
import community.flock.eco.workday.application.user.domain.model.UserAccountPasswordForm
import community.flock.eco.workday.application.user.domain.model.UserForm
import community.flock.eco.workday.application.user.domain.model.UserWithAccount
import community.flock.eco.workday.application.user.domain.ports.UserAccountPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import community.flock.eco.workday.application.user.adapters.outbound.database.model.User as UserEntity
import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserAccountKey as UserAccountKeyEntity
import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserAccountOauth as UserAccountOauthEntity
import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserAccountPassword as UserAccountPasswordEntity

@Component
class UserAccountPersistenceAdapter(
    private val userRepository: UserRepository,
    private val userAccountRepository: UserAccountRepository,
    private val userAccountOauthRepository: UserAccountOauthRepository,
    private val userAccountKeyRepository: UserAccountKeyRepository,
    private val userAccountPasswordRepository: UserAccountPasswordRepository,
    private val entityManager: EntityManager,
) : UserAccountPersistencePort {
    override fun findAll(pageable: Pageable): Page<UserAccount> =
        userAccountRepository
            .findAll(pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllByUserCode(userCode: String): List<UserAccount> =
        userAccountRepository.findByUserCode(userCode).map { it.toDomain() }

    // It joins the transaction of the caller; without one there is nothing to hold the lock
    @Transactional
    override fun findByIdForUpdate(id: Long): UserAccount? =
        userAccountRepository
            .findById(id)
            .toNullable()
            ?.let(entityManager::locked)
            ?.toDomain()

    override fun findPasswordByUserCode(userCode: String): UserWithAccount<UserAccountPassword>? =
        userAccountPasswordRepository
            .findByUserCode(userCode)
            .toNullable()
            ?.withUser()

    override fun findPasswordByUserEmail(email: String): UserWithAccount<UserAccountPassword>? =
        userAccountPasswordRepository
            .findByUserEmailIgnoreCase(email)
            .toNullable()
            ?.withUser()

    override fun findPasswordByResetCode(resetCode: String): UserWithAccount<UserAccountPassword>? =
        userAccountPasswordRepository
            .findByResetCode(resetCode)
            .toNullable()
            ?.withUser()

    override fun findOauthByUserEmail(
        email: String,
        provider: UserAccountOauthProvider,
    ): UserWithAccount<UserAccountOauth>? =
        userAccountOauthRepository
            .findByUserEmailIgnoreCaseContainingAndProvider(email, provider)
            .toNullable()
            ?.withUser()

    override fun findOauthByReference(reference: String): UserWithAccount<UserAccountOauth>? =
        userAccountOauthRepository
            .findByReference(reference)
            .toNullable()
            ?.withUser()

    override fun findKeyByKey(hashedKey: String): UserWithAccount<UserAccountKey>? =
        userAccountKeyRepository
            .findByKey(hashedKey)
            .toNullable()
            ?.withUser()

    override fun findKeysByUserCode(userCode: String): List<UserAccountKey> =
        userAccountKeyRepository.findByUserCode(userCode).map { it.toDomain() }

    // One transaction for the user and its account, as it was when the service owned the transaction:
    // someone who loses a race on a unique constraint leaves no user without an account behind, and
    // the winner's user and account become visible together (KratosIdentityUserResolver relies on it).
    @Transactional
    override fun createPassword(
        form: UserAccountPasswordForm,
        secret: String,
        onUserCreated: (User) -> Unit,
    ): UserWithAccount<UserAccountPassword> =
        userAccountRepository
            .save(UserAccountPasswordEntity(user = form.findOrCreateUser(onUserCreated), secret = secret))
            .withUser()

    @Transactional
    override fun createOauth(
        form: UserAccountOauthForm,
        onUserCreated: (User) -> Unit,
    ): UserWithAccount<UserAccountOauth> =
        userAccountRepository
            .save(
                UserAccountOauthEntity(
                    user = form.findOrCreateUser(onUserCreated),
                    provider = form.provider,
                    reference = form.reference,
                ),
            ).withUser()

    @Transactional
    override fun createPasswordForUser(userCode: String): UserWithAccount<UserAccountPassword>? =
        userRepository
            .findByCode(userCode)
            .toNullable()
            ?.let { UserAccountPasswordEntity(user = it) }
            ?.let(userAccountRepository::save)
            ?.withUser()

    @Transactional
    override fun createKey(
        userCode: String,
        hashedKey: String,
        label: String?,
    ): UserAccountKey? =
        userRepository
            .findByCode(userCode)
            .toNullable()
            ?.let { UserAccountKeyEntity(user = it, key = hashedKey, label = label) }
            ?.let { userAccountRepository.save(it) }
            ?.toDomain()

    // The account is saved as a new object with the same id, as before, so its creation time becomes
    // the moment of this change.
    @Transactional
    override fun updatePassword(account: UserAccountPassword): UserWithAccount<UserAccountPassword> =
        userAccountPasswordRepository
            .findById(account.internalId)
            .orElseThrow()
            .let {
                UserAccountPasswordEntity(
                    id = it.id,
                    user = it.user,
                    secret = account.secret,
                    resetCode = account.resetCode,
                )
            }.let(userAccountRepository::save)
            .withUser()

    @Transactional
    override fun deleteById(id: Long) = userAccountRepository.deleteById(id)

    @Transactional
    override fun deleteIfExists(id: Long) {
        if (userAccountRepository.existsById(id)) {
            userAccountRepository.deleteById(id)
        }
    }

    private fun UserAccountForm.findOrCreateUser(onUserCreated: (User) -> Unit): UserEntity =
        userRepository.findByEmailIgnoreCase(email).toNullable()
            ?: userRepository
                .save(UserForm(email = email, name = name, authorities = authorities).toEntity())
                .also { onUserCreated(it.toDomain()) }
}
