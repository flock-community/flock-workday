package community.flock.eco.workday.application.password.adapters.outbound.crypto

import community.flock.eco.workday.application.password.domain.model.EncryptedValue
import community.flock.eco.workday.application.password.domain.model.PasswordVaultUnavailableException
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.Base64
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class AesGcmPasswordCipherAdapterTest {
    private val cipher = AesGcmPasswordCipherAdapter(ByteArray(32) { it.toByte() })

    @Test
    fun `opens what it encrypted`() {
        val encrypted = cipher.encrypt("correct horse battery staple é√", "entry:password")

        assertEquals("correct horse battery staple é√", cipher.decrypt(encrypted, "entry:password"))
    }

    @Test
    fun `what is stored does not hold the secret and differs every time`() {
        val first = cipher.encrypt("hunter2", "entry:password")
        val second = cipher.encrypt("hunter2", "entry:password")

        assertTrue(first.value.startsWith("v1:"))
        assertFalse(first.value.contains("hunter2"))
        assertFalse(String(Base64.getDecoder().decode(first.value.removePrefix("v1:")), Charsets.ISO_8859_1).contains("hunter2"))
        assertNotEquals(first, second)
    }

    @Test
    fun `a secret does not open as another entry or field`() {
        val encrypted = cipher.encrypt("hunter2", "entry:password")

        assertThrows<PasswordVaultUnavailableException> { cipher.decrypt(encrypted, "other:password") }
        assertThrows<PasswordVaultUnavailableException> { cipher.decrypt(encrypted, "entry:notes") }
    }

    @Test
    fun `a secret does not open with another key, or when it was changed`() {
        val encrypted = cipher.encrypt("hunter2", "entry:password")
        val bytes = Base64.getDecoder().decode(encrypted.value.removePrefix("v1:"))
        bytes[bytes.lastIndex] = (bytes.last().toInt() xor 1).toByte()

        assertThrows<PasswordVaultUnavailableException> {
            AesGcmPasswordCipherAdapter(ByteArray(32) { 7 }).decrypt(encrypted, "entry:password")
        }
        assertThrows<PasswordVaultUnavailableException> {
            cipher.decrypt(EncryptedValue("v1:" + Base64.getEncoder().encodeToString(bytes)), "entry:password")
        }
        assertThrows<PasswordVaultUnavailableException> { cipher.decrypt(EncryptedValue("hunter2"), "entry:password") }
        assertThrows<PasswordVaultUnavailableException> { cipher.decrypt(EncryptedValue("v1:AAAA"), "entry:password") }
    }

    @Test
    fun `the key must be 32 bytes`() {
        assertThrows<IllegalArgumentException> { AesGcmPasswordCipherAdapter(ByteArray(16)) }
    }

    @Test
    fun `without a key nothing is stored or opened`() {
        val unconfigured = UnconfiguredPasswordCipherAdapter()

        assertThrows<PasswordVaultUnavailableException> { unconfigured.encrypt("hunter2", "entry:password") }
        assertThrows<PasswordVaultUnavailableException> { unconfigured.decrypt(EncryptedValue("v1:AAAA"), "entry:password") }
    }
}
