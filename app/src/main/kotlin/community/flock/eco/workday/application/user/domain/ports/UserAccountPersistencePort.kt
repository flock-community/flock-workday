package community.flock.eco.workday.application.user.domain.ports

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserAccount
import community.flock.eco.workday.application.user.domain.model.UserAccountKey
import community.flock.eco.workday.application.user.domain.model.UserAccountOauth
import community.flock.eco.workday.application.user.domain.model.UserAccountOauthForm
import community.flock.eco.workday.application.user.domain.model.UserAccountOauthProvider
import community.flock.eco.workday.application.user.domain.model.UserAccountPassword
import community.flock.eco.workday.application.user.domain.model.UserAccountPasswordForm
import community.flock.eco.workday.application.user.domain.model.UserWithAccount

interface UserAccountPersistencePort {
    fun findAll(pageable: Pageable): Page<UserAccount>

    fun findAllByUserCode(userCode: String): List<UserAccount>

    /** The account with [id], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByIdForUpdate(id: Long): UserAccount?

    fun findPasswordByUserCode(userCode: String): UserWithAccount<UserAccountPassword>?

    /** Ignores case. */
    fun findPasswordByUserEmail(email: String): UserWithAccount<UserAccountPassword>?

    fun findPasswordByResetCode(resetCode: String): UserWithAccount<UserAccountPassword>?

    /** The account of the provider whose user's email contains the given text, ignoring case. */
    fun findOauthByUserEmail(
        email: String,
        provider: UserAccountOauthProvider,
    ): UserWithAccount<UserAccountOauth>?

    fun findOauthByReference(reference: String): UserWithAccount<UserAccountOauth>?

    fun findKeyByKey(hashedKey: String): UserWithAccount<UserAccountKey>?

    fun findKeysByUserCode(userCode: String): List<UserAccountKey>

    /**
     * Saves a password account for the user with the form's email, who is created when there is none,
     * as one unit of work. [onUserCreated] is called with a user that was created.
     */
    fun createPassword(
        form: UserAccountPasswordForm,
        secret: String,
        onUserCreated: (User) -> Unit,
    ): UserWithAccount<UserAccountPassword>

    /** As [createPassword], for an account of an OAuth provider. */
    fun createOauth(
        form: UserAccountOauthForm,
        onUserCreated: (User) -> Unit,
    ): UserWithAccount<UserAccountOauth>

    /** A password account without a password, for an existing user. */
    fun createPasswordForUser(userCode: String): UserWithAccount<UserAccountPassword>?

    fun createKey(
        userCode: String,
        hashedKey: String,
        label: String?,
    ): UserAccountKey?

    /** Replaces the secret and the reset code of an existing password account. */
    fun updatePassword(account: UserAccountPassword): UserWithAccount<UserAccountPassword>

    fun deleteById(id: Long)

    fun deleteIfExists(id: Long)
}
