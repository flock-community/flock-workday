package community.flock.eco.workday.application.password.config

import community.flock.eco.workday.application.config.properties.PasswordProperties
import community.flock.eco.workday.application.password.adapters.outbound.crypto.AesGcmPasswordCipherAdapter
import community.flock.eco.workday.application.password.adapters.outbound.crypto.UnconfiguredPasswordCipherAdapter
import community.flock.eco.workday.application.password.adapters.outbound.database.PasswordAuditPersistenceAdapter
import community.flock.eco.workday.application.password.adapters.outbound.database.PasswordPersistenceAdapter
import community.flock.eco.workday.application.password.adapters.outbound.database.PasswordTransactionAdapter
import community.flock.eco.workday.application.password.adapters.outbound.user.PasswordUserAdapter
import community.flock.eco.workday.application.password.domain.ports.PasswordCipherPort
import community.flock.eco.workday.application.password.domain.services.PasswordService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.util.Base64

@Configuration
class PasswordConfiguration {
    @Bean
    fun passwordService(
        properties: PasswordProperties,
        passwordPersistenceAdapter: PasswordPersistenceAdapter,
        passwordAuditPersistenceAdapter: PasswordAuditPersistenceAdapter,
        passwordTransactionAdapter: PasswordTransactionAdapter,
        passwordUserAdapter: PasswordUserAdapter,
    ) = PasswordService(
        passwordRepository = passwordPersistenceAdapter,
        cipher = properties.cipher(),
        audit = passwordAuditPersistenceAdapter,
        transaction = passwordTransactionAdapter,
        userPort = passwordUserAdapter,
        clock = Clock.systemUTC(),
    )

    /** A key that is set but is not a key stops the application; one that is not set only stops the password manager. */
    private fun PasswordProperties.cipher(): PasswordCipherPort =
        when {
            encryptionKey.isBlank() -> UnconfiguredPasswordCipherAdapter()
            else ->
                AesGcmPasswordCipherAdapter(
                    runCatching { Base64.getDecoder().decode(encryptionKey.trim()) }
                        .getOrElse { throw IllegalStateException("flock.eco.workday.password.encryption-key is not base64") },
                )
        }
}
