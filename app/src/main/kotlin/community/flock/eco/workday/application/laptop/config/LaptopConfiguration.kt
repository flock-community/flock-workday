package community.flock.eco.workday.application.laptop.config

import community.flock.eco.workday.application.laptop.adapters.outbound.database.LaptopPersistenceAdapter
import community.flock.eco.workday.application.laptop.adapters.outbound.person.LaptopPersonAdapter
import community.flock.eco.workday.application.laptop.domain.services.LaptopService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class LaptopConfiguration {
    @Bean
    fun laptopService(
        laptopPersistenceAdapter: LaptopPersistenceAdapter,
        laptopPersonAdapter: LaptopPersonAdapter,
    ) = LaptopService(
        laptopRepository = laptopPersistenceAdapter,
        personPort = laptopPersonAdapter,
    )
}
