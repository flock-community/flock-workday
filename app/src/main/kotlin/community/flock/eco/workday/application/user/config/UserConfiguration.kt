package community.flock.eco.workday.application.user.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder

/**
 * The user slice's beans, repositories and entities are picked up by the application-wide
 * scans in ApplicationConfiguration; this only adds what scanning cannot.
 */
@Configuration
@EnableConfigurationProperties(UserProperties::class)
class UserConfiguration {
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()
}
