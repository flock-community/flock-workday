package community.flock.eco.workday.application.password.domain.model

import java.net.URI
import java.net.URLDecoder
import java.nio.ByteBuffer
import java.time.Instant
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * The set-up of time-based one-time passwords (TOTP, RFC 6238), as an authenticator app
 * holds it: the shared [secret] in base32, and how a code is made from it. Most websites
 * use the defaults: SHA-1, six digits and a new code every thirty seconds.
 */
data class Totp(
    val secret: String,
    val algorithm: Algorithm = Algorithm.SHA1,
    val digits: Int = 6,
    val period: Int = 30,
) {
    enum class Algorithm(
        val mac: String,
    ) {
        SHA1("HmacSHA1"),
        SHA256("HmacSHA256"),
        SHA512("HmacSHA512"),
    }

    /** The code that is valid at [instant]. */
    fun codeAt(instant: Instant): OtpCode {
        val counter = instant.epochSecond / period
        val key = SecretKeySpec(decodeBase32(secret), algorithm.mac)
        val hash =
            Mac
                .getInstance(key.algorithm)
                .apply { init(key) }
                .doFinal(ByteBuffer.allocate(Long.SIZE_BYTES).putLong(counter).array())
        // Dynamic truncation (RFC 4226): the last four bits say where the code is in the hash
        val offset = hash.last().toInt() and 0x0f
        val binary =
            ((hash[offset].toInt() and 0x7f) shl 24) or
                ((hash[offset + 1].toInt() and 0xff) shl 16) or
                ((hash[offset + 2].toInt() and 0xff) shl 8) or
                (hash[offset + 3].toInt() and 0xff)
        return OtpCode(
            code = (binary % POWERS_OF_TEN[digits]).toString().padStart(digits, '0'),
            period = period,
            remainingSeconds = (period - instant.epochSecond % period).toInt(),
        )
    }

    /** The set-up as the otpauth:// address an authenticator app reads; this is what is stored, encrypted. */
    fun toUri(): String = "otpauth://totp/?secret=$secret&algorithm=$algorithm&digits=$digits&period=$period"

    // The secret makes every code, so it stays out of logs and error messages
    override fun toString(): String = "Totp(algorithm=$algorithm, digits=$digits, period=$period)"

    companion object {
        private const val BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
        private val POWERS_OF_TEN = intArrayOf(1, 10, 100, 1_000, 10_000, 100_000, 1_000_000, 10_000_000, 100_000_000)

        /**
         * Reads what a website gives when two-factor authentication is set up: the
         * otpauth:// address behind the QR code, or the key to type in by hand (base32,
         * often shown in groups of four).
         */
        fun parse(input: String): Totp {
            val text = input.trim()
            return if (text.startsWith("otpauth://", ignoreCase = true)) parseUri(text) else Totp(secret = normalizeSecret(text))
        }

        private fun parseUri(text: String): Totp {
            val uri =
                runCatching {
                    URI(
                        text,
                    )
                }.getOrElse { throw PasswordOtpInvalidException("The one-time password address cannot be read") }
            if (!uri.host.orEmpty().equals("totp", ignoreCase = true)) {
                throw PasswordOtpInvalidException("Only time-based one-time passwords (TOTP) are supported")
            }
            val parameters =
                uri.rawQuery
                    .orEmpty()
                    .split("&")
                    .filter { it.contains("=") }
                    .associate { it.substringBefore("=").lowercase() to URLDecoder.decode(it.substringAfter("="), Charsets.UTF_8) }
            val secret = parameters["secret"] ?: throw PasswordOtpInvalidException("The one-time password address has no secret")
            val algorithm =
                parameters["algorithm"]?.let { name ->
                    Algorithm.entries.find { it.name.equals(name.replace("-", ""), ignoreCase = true) }
                        ?: throw PasswordOtpInvalidException("One-time passwords with $name are not supported")
                } ?: Algorithm.SHA1
            val digits =
                parameters["digits"]?.let {
                    it.toIntOrNull()?.takeIf { digits -> digits in 6..8 }
                        ?: throw PasswordOtpInvalidException("A one-time password has 6 to 8 digits")
                }
                    ?: 6
            val period =
                parameters["period"]?.let {
                    it.toIntOrNull()?.takeIf { period -> period in 5..300 }
                        ?: throw PasswordOtpInvalidException("A one-time password lasts 5 to 300 seconds")
                }
                    ?: 30
            return Totp(secret = normalizeSecret(secret), algorithm = algorithm, digits = digits, period = period)
        }

        private fun normalizeSecret(text: String): String {
            val secret = text.filterNot { it.isWhitespace() || it == '-' }.trimEnd('=').uppercase()
            if (secret.isEmpty() || secret.any { it !in BASE32_ALPHABET } || decodeBase32(secret).isEmpty()) {
                throw PasswordOtpInvalidException(
                    "The one-time password key must be the base32 key or the otpauth:// address the website shows",
                )
            }
            return secret
        }

        private fun decodeBase32(secret: String): ByteArray {
            val bytes = ArrayList<Byte>(secret.length * 5 / 8)
            var buffer = 0
            var bits = 0
            secret.forEach { char ->
                buffer = (buffer shl 5) or BASE32_ALPHABET.indexOf(char)
                bits += 5
                if (bits >= 8) {
                    bits -= 8
                    bytes.add((buffer shr bits).toByte())
                    buffer = buffer and ((1 shl bits) - 1)
                }
            }
            return bytes.toByteArray()
        }
    }
}
