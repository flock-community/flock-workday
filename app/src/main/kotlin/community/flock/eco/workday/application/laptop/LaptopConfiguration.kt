package community.flock.eco.workday.application.laptop

import community.flock.eco.workday.application.person.PersonPersistenceAdapter
import community.flock.eco.workday.domain.laptop.LaptopService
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
