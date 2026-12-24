package community.flock.eco.workday.application.user.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.user.domain.model.GeneratedKey
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserAccounNewPasswordMatchesOldPasswordException
import community.flock.eco.workday.application.user.domain.model.UserAccount
import community.flock.eco.workday.application.user.domain.model.UserAccountExistsException
import community.flock.eco.workday.application.user.domain.model.UserAccountKey
import community.flock.eco.workday.application.user.domain.model.UserAccountNewPasswordEvent
import community.flock.eco.workday.application.user.domain.model.UserAccountNotFoundForUserCode
import community.flock.eco.workday.application.user.domain.model.UserAccountNotFoundForUserEmail
import community.flock.eco.workday.application.user.domain.model.UserAccountNotFoundWrongOldPasswordException
import community.flock.eco.workday.application.user.domain.model.UserAccountOauth
import community.flock.eco.workday.application.user.domain.model.UserAccountOauthForm
import community.flock.eco.workday.application.user.domain.model.UserAccountOauthProvider
import community.flock.eco.workday.application.user.domain.model.UserAccountPassword
import community.flock.eco.workday.application.user.domain.model.UserAccountPasswordForm
import community.flock.eco.workday.application.user.domain.model.UserAccountPasswordResetEvent
import community.flock.eco.workday.application.user.domain.model.UserAccountResetCodeGeneratedEvent
import community.flock.eco.workday.application.user.domain.model.UserCreateEvent
import community.flock.eco.workday.application.user.domain.model.UserWithAccount
import community.flock.eco.workday.application.user.domain.ports.AuditPort
import community.flock.eco.workday.application.user.domain.ports.PasswordHashPort
import community.flock.eco.workday.application.user.domain.ports.UserAccountPersistencePort
import community.flock.eco.workday.application.user.domain.ports.UserPersistencePort
import java.security.MessageDigest
import java.util.UUID

class UserAccountService(
    private val userRepository: UserPersistencePort,
    private val userAccountRepository: UserAccountPersistencePort,
    private val passwordHashPort: PasswordHashPort,
    private val applicationEventPublisher: ApplicationEventPublisherPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun findAll(pageable: Pageable): Page<UserAccount> = userAccountRepository.findAll(pageable)

    fun findUserAccountByUserCode(code: String): List<UserAccount> = userAccountRepository.findAllByUserCode(code)

    fun findUserAccountPasswordByUserCode(code: String): UserWithAccount<UserAccountPassword>? =
        userAccountRepository.findPasswordByUserCode(code)

    fun findUserAccountPasswordByUserEmail(email: String): UserWithAccount<UserAccountPassword>? =
        userAccountRepository.findPasswordByUserEmail(email)

    fun findUserAccountPasswordByResetCode(resetCode: String): UserWithAccount<UserAccountPassword>? =
        userAccountRepository.findPasswordByResetCode(resetCode)

    fun findUserAccountOauthByUserEmail(
        email: String,
        provider: UserAccountOauthProvider,
    ): UserWithAccount<UserAccountOauth>? = userAccountRepository.findOauthByUserEmail(email, provider)

    fun findUserAccountOauthByReference(reference: String): UserWithAccount<UserAccountOauth>? =
        userAccountRepository.findOauthByReference(reference)

    fun findUserAccountKeyByKey(key: String): UserWithAccount<UserAccountKey>? = userAccountRepository.findKeyByKey(hashKey(key))

    fun createUserAccountPassword(form: UserAccountPasswordForm): UserWithAccount<UserAccountPassword> =
        findUserAccountPasswordByUserEmail(form.email)
            ?.let { throw UserAccountExistsException(it) }
            .let {
                transaction.inTransaction {
                    userAccountRepository
                        .createPassword(form, passwordHashPort.hash(form.password), ::userCreated)
                        .also { audit.recordAccount(old = null, new = it.account) }
                }
            }

    fun createUserAccountOauth(form: UserAccountOauthForm): UserWithAccount<UserAccountOauth> =
        findUserAccountOauthByUserEmail(form.email, form.provider)
            ?.let { throw UserAccountExistsException(it) }
            .let {
                transaction.inTransaction {
                    userAccountRepository
                        .createOauth(form, ::userCreated)
                        .also { audit.recordAccount(old = null, new = it.account) }
                }
            }

    fun createUserAccountPasswordWithoutPassword(userCode: String): UserWithAccount<UserAccountPassword>? =
        findUserAccountPasswordByUserCode(userCode)
            ?.let { throw UserAccountExistsException(it) }
            .let {
                transaction.inTransaction {
                    userAccountRepository
                        .createPasswordForUser(userCode)
                        ?.also { audit.recordAccount(old = null, new = it.account) }
                }
            }

    fun generateResetCodeForUserEmail(email: String): String =
        findUserAccountPasswordByUserEmail(email)
            ?.account
            ?.generateResetCode()
            ?.let(::updatePassword)
            ?.account
            ?.also { applicationEventPublisher.publishEvent(UserAccountResetCodeGeneratedEvent(it)) }
            ?.run { resetCode!! }
            ?: throw UserAccountNotFoundForUserEmail(email)

    fun generateResetCodeForUserCode(code: String): String =
        findUserAccountPasswordByUserCode(code)
            ?.account
            ?.generateResetCode()
            ?.let(::updatePassword)
            ?.account
            ?.also { applicationEventPublisher.publishEvent(UserAccountResetCodeGeneratedEvent(it)) }
            ?.run { resetCode!! }
            ?: throw UserAccountNotFoundForUserCode(code)

    fun resetPasswordWithResetCode(
        resetCode: String,
        password: String,
    ) = findUserAccountPasswordByResetCode(resetCode)
        ?.account
        ?.resetPassword(password)
        ?.let(::updatePassword)
        ?.let { applicationEventPublisher.publishEvent(UserAccountPasswordResetEvent(it.account)) }

    fun resetPasswordWithNew(
        userCode: String,
        oldPassword: String,
        newPassword: String,
    ) = userRepository
        .findByCode(userCode)
        ?.let { findUserAccountPasswordByUserEmail(it.email) }
        ?.account
        ?.apply {
            if (!passwordHashPort.matches(oldPassword, this.secret)) {
                throw UserAccountNotFoundWrongOldPasswordException()
            }
        }?.apply {
            if (passwordHashPort.matches(newPassword, this.secret)) {
                throw UserAccounNewPasswordMatchesOldPasswordException()
            }
        }?.resetPassword(newPassword)
        ?.let(::updatePassword)
        ?.let { applicationEventPublisher.publishEvent(UserAccountNewPasswordEvent(it.account)) }

    fun generateKeyForUserCode(
        userCode: String,
        label: String?,
    ): GeneratedKey? {
        val plainKey = UUID.randomUUID().toString()
        return transaction
            .inTransaction {
                userAccountRepository
                    .createKey(userCode, hashKey(plainKey), label)
                    ?.also { audit.recordAccount(old = null, new = it) }
            }?.let { GeneratedKey(id = it.internalId, plainKey = plainKey, label = it.label) }
    }

    fun revokeKeyByIdForUserCode(
        userCode: String,
        keyId: Long,
    ) = userAccountRepository
        .findKeysByUserCode(userCode)
        .find {
            it.internalId == keyId
        }?.run {
            deleteById(internalId)
        }

    /** Deletes the account with this id, whoever it belongs to; an id that does not exist is ignored. */
    fun deleteById(id: Long) {
        transaction.inTransaction {
            userAccountRepository.findByIdForUpdate(id)?.let { existing ->
                userAccountRepository.deleteIfExists(id)
                audit.recordAccount(old = existing, new = null)
            }
        }
    }

    private fun updatePassword(account: UserAccountPassword): UserWithAccount<UserAccountPassword> =
        transaction.inTransaction {
            val existing = userAccountRepository.findByIdForUpdate(account.internalId)
            userAccountRepository.updatePassword(account).also { audit.recordAccount(old = existing, new = it.account) }
        }

    // Within the unit of work of the account that the user is created for
    private fun userCreated(user: User) {
        audit.record(old = null, new = user)
        applicationEventPublisher.publishEvent(UserCreateEvent(user))
    }

    private fun UserAccountPassword.generateResetCode() =
        UserAccountPassword(
            internalId = internalId,
            userCode = userCode,
            created = created,
            secret = null,
            resetCode = UUID.randomUUID().toString(),
        )

    private fun UserAccountPassword.resetPassword(password: String) =
        UserAccountPassword(
            internalId = internalId,
            userCode = userCode,
            created = created,
            secret = passwordHashPort.hash(password),
            resetCode = null,
        )

    private fun hashKey(plainKey: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest
            .digest(plainKey.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }
}
