package community.flock.eco.workday.application.password.domain.model

import java.time.Instant

/**
 * A login for a website in the password manager. The name, the address and the username
 * are readable, [password], [otp] (the set-up of the one-time passwords for two-factor
 * authentication) and [notes] are only held encrypted. An entry belongs to the user that
 * made it ([ownerCode]); when it is [shared], everybody who may use the password manager
 * sees it as well.
 */
data class PasswordEntry(
    val internalId: Long,
    val code: String,
    val name: String,
    val url: String?,
    val username: String?,
    val password: EncryptedValue,
    val otp: EncryptedValue?,
    val notes: EncryptedValue?,
    val shared: Boolean,
    val ownerCode: String,
    val updatedAt: Instant,
) {
    val hasOtp: Boolean get() = otp != null

    fun isOwnedBy(actor: PasswordActor): Boolean = ownerCode == actor.userCode

    fun isVisibleTo(actor: PasswordActor): Boolean = shared || isOwnedBy(actor)
}
