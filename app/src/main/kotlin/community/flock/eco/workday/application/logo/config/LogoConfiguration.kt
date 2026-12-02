package community.flock.eco.workday.application.logo.config

import community.flock.eco.workday.application.logo.adapters.outbound.database.LogoPersistenceAdapter
import community.flock.eco.workday.application.logo.domain.services.LogoService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class LogoConfiguration {
    @Bean
    fun logoService(logoPersistenceAdapter: LogoPersistenceAdapter) = LogoService(logoPersistenceAdapter)
}
