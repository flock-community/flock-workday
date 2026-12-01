package community.flock.eco.workday.application.laptop.config

import community.flock.eco.workday.application.laptop.domain.LaptopService
import community.flock.eco.workday.application.laptop.repository.LaptopPersistenceAdapter
import community.flock.eco.workday.application.person.repository.PersonPersistenceAdapter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class LaptopConfiguration {
    @Bean
    fun laptopService(
        laptopPersistenceAdapter: LaptopPersistenceAdapter,
        personPersistenceAdapter: PersonPersistenceAdapter,
    ) = LaptopService(
        laptopRepository = laptopPersistenceAdapter,
        personRepository = personPersistenceAdapter,
    )
}
