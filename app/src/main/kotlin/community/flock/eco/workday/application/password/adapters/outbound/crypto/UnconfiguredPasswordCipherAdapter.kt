package community.flock.eco.workday.application.password.adapters.outbound.crypto

import community.flock.eco.workday.application.password.domain.model.EncryptedValue
import community.flock.eco.workday.application.password.domain.model.PasswordVaultUnavailableException
import community.flock.eco.workday.application.password.domain.ports.PasswordCipherPort

/**
 * Stands in when no encryption key is set: the application starts, but the password
 * manager stores and opens nothing. A password is never stored unencrypted.
 */
class UnconfiguredPasswordCipherAdapter : PasswordCipherPort {
    override fun encrypt(
        plainText: String,
        context: String,
    ): EncryptedValue = throw unavailable()

    override fun decrypt(
        encrypted: EncryptedValue,
        context: String,
    ): String = throw unavailable()

    private fun unavailable() =
        PasswordVaultUnavailableException("The password manager has no encryption key yet (flock.eco.workday.password.encryption-key)")
}
