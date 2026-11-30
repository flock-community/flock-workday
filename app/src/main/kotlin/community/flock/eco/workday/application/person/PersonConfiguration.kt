package community.flock.eco.workday.application.person

import community.flock.eco.workday.application.user.UserPersistenceAdapter
import community.flock.eco.workday.domain.person.PersonService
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
