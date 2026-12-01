package community.flock.eco.workday.application.person.config

import community.flock.eco.workday.application.person.domain.PersonService
import community.flock.eco.workday.application.person.repository.PersonPersistenceAdapter
import community.flock.eco.workday.application.user.repository.UserPersistenceAdapter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class PersonConfiguration {
    @Bean
    fun personService(
        personPersistenceAdapter: PersonPersistenceAdapter,
        userPersistenceAdapter: UserPersistenceAdapter,
    ) = PersonService(
        personRepository = personPersistenceAdapter,
        userRepository = userPersistenceAdapter,
    )
}
