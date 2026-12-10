package community.flock.eco.workday.application.password.domain.model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class TotpTest {
    // The test vectors of RFC 6238, appendix B: eight digits, a code every thirty seconds
    private val sha1 = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ"
    private val sha256 = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZA"
    private val sha512 = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNA"

    private fun code(
        secret: String,
        algorithm: Totp.Algorithm,
        epochSecond: Long,
    ) = Totp(secret, algorithm, digits = 8).codeAt(Instant.ofEpochSecond(epochSecond)).code

    @Test
    fun `makes the codes of RFC 6238 with SHA-1`() {
        assertEquals("94287082", code(sha1, Totp.Algorithm.SHA1, 59))
        assertEquals("07081804", code(sha1, Totp.Algorithm.SHA1, 1111111109))
        assertEquals("89005924", code(sha1, Totp.Algorithm.SHA1, 1234567890))
        assertEquals("65353130", code(sha1, Totp.Algorithm.SHA1, 20000000000))
    }

    @Test
    fun `makes the codes of RFC 6238 with SHA-256 and SHA-512`() {
        assertEquals("46119246", code(sha256, Totp.Algorithm.SHA256, 59))
        assertEquals("91819424", code(sha256, Totp.Algorithm.SHA256, 1234567890))
        assertEquals("90693936", code(sha512, Totp.Algorithm.SHA512, 59))
        assertEquals("93441116", code(sha512, Totp.Algorithm.SHA512, 1234567890))
    }

    @Test
    fun `a code has six digits by default and says how long it still lasts`() {
        val otp = Totp(sha1).codeAt(Instant.ofEpochSecond(59))

        assertEquals("287082", otp.code)
        assertEquals(30, otp.period)
        assertEquals(1, otp.remainingSeconds)
        assertEquals(30, Totp(sha1).codeAt(Instant.ofEpochSecond(60)).remainingSeconds)
    }

    @Test
    fun `reads a key typed in by hand, in groups and in lower case`() {
        assertEquals(Totp("JBSWY3DPEHPK3PXP"), Totp.parse(" jbsw y3dp-ehpk 3pxp "))
        assertEquals(Totp("JBSWY3DPEHPK3PXP"), Totp.parse("JBSWY3DPEHPK3PXP===="))
    }

    @Test
    fun `reads the otpauth address behind a QR code`() {
        assertEquals(
            Totp("JBSWY3DPEHPK3PXP", Totp.Algorithm.SHA256, digits = 8, period = 60),
            Totp.parse("otpauth://totp/Flock:bert%40sesam.straat?secret=jbswy3dpehpk3pxp&issuer=Flock&algorithm=SHA256&digits=8&period=60"),
        )
        assertEquals(Totp("JBSWY3DPEHPK3PXP"), Totp.parse("otpauth://totp/Flock?secret=JBSWY3DPEHPK3PXP"))
    }

    @Test
    fun `what is stored reads back as the same set-up`() {
        val totp = Totp("JBSWY3DPEHPK3PXP", Totp.Algorithm.SHA512, digits = 7, period = 45)

        assertEquals(totp, Totp.parse(totp.toUri()))
    }

    @Test
    fun `refuses what is not a time-based one-time password key`() {
        assertThrows<PasswordOtpInvalidException> { Totp.parse("not a key!") }
        assertThrows<PasswordOtpInvalidException> { Totp.parse("   ") }
        assertThrows<PasswordOtpInvalidException> { Totp.parse("A") }
        assertThrows<PasswordOtpInvalidException> { Totp.parse("otpauth://hotp/Flock?secret=JBSWY3DPEHPK3PXP&counter=1") }
        assertThrows<PasswordOtpInvalidException> { Totp.parse("otpauth://totp/Flock?issuer=Flock") }
        assertThrows<PasswordOtpInvalidException> { Totp.parse("otpauth://totp/Flock?secret=JBSWY3DPEHPK3PXP&digits=12") }
        assertThrows<PasswordOtpInvalidException> { Totp.parse("otpauth://totp/Flock?secret=JBSWY3DPEHPK3PXP&period=0") }
        assertThrows<PasswordOtpInvalidException> { Totp.parse("otpauth://totp/Flock?secret=JBSWY3DPEHPK3PXP&algorithm=MD5") }
    }

    @Test
    fun `does not show its secret`() {
        assertFalse(Totp("JBSWY3DPEHPK3PXP").toString().contains("JBSWY3DPEHPK3PXP"))
    }
}
