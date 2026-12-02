package community.flock.eco.workday.application.user.adapters.inbound.security

import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserAccountKey
import community.flock.eco.workday.application.user.domain.model.UserAccountOauth
import community.flock.eco.workday.application.user.domain.model.UserAccountOauthProvider
import community.flock.eco.workday.application.user.domain.model.UserAccountPassword
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextImpl
import org.springframework.security.oauth2.core.oidc.OidcIdToken
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.time.Instant
import java.time.LocalDateTime

/**
 * Spring Session stores the security context in the database with Java serialization, so a principal
 * that cannot be serialized breaks the login: the session is never saved.
 */
class UserSecuritySerializationTest {
    private val created = LocalDateTime.of(2024, 1, 1, 12, 0)
    private val password = UserAccountPassword(1, "user-code", created, secret = "hash")
    private val oauth = UserAccountOauth(2, "user-code", created, "sub", UserAccountOauthProvider.GOOGLE)
    private val key = UserAccountKey(3, "user-code", created, "key", "label")
    private val user =
        User(
            internalId = 1,
            code = "user-code",
            name = "Tommy",
            email = "tommy@example.com",
            enabled = true,
            authorities = setOf("PersonAuthority.READ"),
            accounts = setOf(password, oauth, key),
            created = created,
        )

    @Test
    fun `the principal of a password login survives the session store`() {
        assertEquals("user-code", storedAndRead(UserSecurityPassword(user, password)).name)
    }

    @Test
    fun `the principal of a key login survives the session store`() {
        assertEquals("user-code", storedAndRead(UserSecurityKey(user, key)).name)
    }

    @Test
    fun `the principal of an oauth login survives the session store`() {
        val token = OidcIdToken("token", Instant.EPOCH, Instant.EPOCH.plusSeconds(60), mapOf("sub" to "sub"))
        assertEquals("user-code", storedAndRead(UserSecurityOauth2(user, oauth, token)).name)
    }

    private fun storedAndRead(principal: Any): SecurityContextImpl {
        val context = SecurityContextImpl(UsernamePasswordAuthenticationToken(principal, null, emptyList()))
        val bytes = ByteArrayOutputStream().also { ObjectOutputStream(it).use { out -> out.writeObject(context) } }.toByteArray()
        return ObjectInputStream(ByteArrayInputStream(bytes)).use { it.readObject() as SecurityContextImpl }
    }

    private val SecurityContextImpl.name: String get() = authentication.name
}
