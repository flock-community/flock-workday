package community.flock.eco.workday.application.logo

import community.flock.eco.workday.domain.logo.LogoService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class LogoConfiguration {
    @Bean
    fun logoService(logoPersistenceAdapter: LogoPersistenceAdapter) = LogoService(logoPersistenceAdapter)
}
