package community.flock.eco.workday.application.password.domain.ports

import community.flock.eco.workday.application.password.domain.model.EncryptedValue

/**
 * Encrypts the secrets of the password manager before they are stored, and opens them
 * again. The [context] says which secret of which entry it is; a value only opens with
 * the context it was encrypted with, so a stored secret cannot be moved to another entry.
 */
interface PasswordCipherPort {
    fun encrypt(
        plainText: String,
        context: String,
    ): EncryptedValue

    fun decrypt(
        encrypted: EncryptedValue,
        context: String,
    ): String
}
