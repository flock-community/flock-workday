package community.flock.eco.workday.application.password.adapters.outbound.crypto

import community.flock.eco.workday.application.password.domain.model.EncryptedValue
import community.flock.eco.workday.application.password.domain.model.PasswordVaultUnavailableException
import community.flock.eco.workday.application.password.domain.ports.PasswordCipherPort
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Encrypts with AES-256 in GCM mode. Every value gets a random nonce of its own, and the
 * context is authenticated with it: a stored value that was changed, or copied to another
 * entry or field, does not open. A stored value reads `v1:<base64 of nonce and
 * ciphertext>`; the version in front leaves room to change the key or the scheme later.
 */
class AesGcmPasswordCipherAdapter(
    key: ByteArray,
) : PasswordCipherPort {
    private val key = SecretKeySpec(key, "AES")
    private val random = SecureRandom()

    init {
        require(key.size == KEY_BYTES) { "The encryption key of the password manager must be $KEY_BYTES bytes, base64 encoded" }
    }

    override fun encrypt(
        plainText: String,
        context: String,
    ): EncryptedValue {
        val nonce = ByteArray(NONCE_BYTES).also(random::nextBytes)
        val cipherText = cipher(Cipher.ENCRYPT_MODE, nonce, context).doFinal(plainText.toByteArray())
        return EncryptedValue(VERSION + Base64.getEncoder().encodeToString(nonce + cipherText))
    }

    override fun decrypt(
        encrypted: EncryptedValue,
        context: String,
    ): String =
        try {
            require(encrypted.value.startsWith(VERSION))
            val bytes = Base64.getDecoder().decode(encrypted.value.removePrefix(VERSION))
            require(bytes.size >= NONCE_BYTES + TAG_BITS / 8)
            val nonce = bytes.copyOfRange(0, NONCE_BYTES)
            String(cipher(Cipher.DECRYPT_MODE, nonce, context).doFinal(bytes, NONCE_BYTES, bytes.size - NONCE_BYTES))
        } catch (e: GeneralSecurityException) {
            throw unreadable()
        } catch (e: IllegalArgumentException) {
            throw unreadable()
        }

    private fun cipher(
        mode: Int,
        nonce: ByteArray,
        context: String,
    ): Cipher =
        Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(mode, key, GCMParameterSpec(TAG_BITS, nonce))
            updateAAD(context.toByteArray())
        }

    // Says nothing about the value or the key, and leaves the cause out: it could hold either
    private fun unreadable() =
        PasswordVaultUnavailableException("This password cannot be opened with the encryption key of the password manager")

    companion object {
        const val KEY_BYTES = 32
        private const val NONCE_BYTES = 12
        private const val TAG_BITS = 128
        private const val VERSION = "v1:"
    }
}
