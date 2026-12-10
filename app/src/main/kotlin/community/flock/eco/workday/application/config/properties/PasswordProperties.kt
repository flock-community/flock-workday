package community.flock.eco.workday.application.config.properties

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * [encryptionKey] is the key the password manager encrypts its secrets with: 32 random
 * bytes, base64 encoded (`openssl rand -base64 32`). Without it the application starts,
 * but the password manager stores and opens nothing. Whoever loses the key loses the
 * passwords that were stored with it.
 */
@ConfigurationProperties(prefix = "flock.eco.workday.password")
data class PasswordProperties(
    val encryptionKey: String = "",
) {
    override fun toString() = "PasswordProperties(encryptionKey=${if (encryptionKey.isBlank()) "not set" else "***"})"
}
