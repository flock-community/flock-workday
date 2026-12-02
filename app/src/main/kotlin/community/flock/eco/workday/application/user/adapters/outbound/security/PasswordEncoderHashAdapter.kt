package community.flock.eco.workday.application.user.adapters.outbound.security

import community.flock.eco.workday.application.user.domain.ports.PasswordHashPort
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

/** Hashes passwords with the application's [PasswordEncoder], the one the form login checks them with. */
@Component
class PasswordEncoderHashAdapter(
    private val passwordEncoder: PasswordEncoder,
) : PasswordHashPort {
    override fun hash(password: String): String = passwordEncoder.encode(password)

    override fun matches(
        password: String,
        hash: String?,
    ): Boolean = passwordEncoder.matches(password, hash)
}
