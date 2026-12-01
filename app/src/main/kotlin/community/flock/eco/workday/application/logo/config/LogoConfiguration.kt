package community.flock.eco.workday.application.logo.config

import community.flock.eco.workday.application.logo.domain.LogoService
import community.flock.eco.workday.application.logo.repository.LogoPersistenceAdapter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class LogoConfiguration {
    @Bean
    fun logoService(logoPersistenceAdapter: LogoPersistenceAdapter) = LogoService(logoPersistenceAdapter)
}
