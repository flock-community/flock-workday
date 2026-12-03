package community.flock.eco.workday.application.person.config

import community.flock.eco.workday.application.person.adapters.outbound.contract.PersonContractAdapter
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter
import community.flock.eco.workday.application.person.adapters.outbound.event.PersonEventAdapter
import community.flock.eco.workday.application.person.adapters.outbound.leaveday.PersonLeaveDayAdapter
import community.flock.eco.workday.application.person.adapters.outbound.sickday.PersonSickDayAdapter
import community.flock.eco.workday.application.person.adapters.outbound.user.PersonUserAdapter
import community.flock.eco.workday.application.person.adapters.outbound.workday.PersonWorkDayAdapter
import community.flock.eco.workday.application.person.domain.services.PersonReportService
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class PersonConfiguration {
    @Bean
    fun personService(
        personPersistenceAdapter: PersonPersistenceAdapter,
        personUserAdapter: PersonUserAdapter,
    ) = PersonService(
        personRepository = personPersistenceAdapter,
        userPort = personUserAdapter,
    )

    @Bean
    fun personReportService(
        personContractAdapter: PersonContractAdapter,
        personWorkDayAdapter: PersonWorkDayAdapter,
        personSickDayAdapter: PersonSickDayAdapter,
        personLeaveDayAdapter: PersonLeaveDayAdapter,
        personEventAdapter: PersonEventAdapter,
    ) = PersonReportService(
        contractPort = personContractAdapter,
        workDayPort = personWorkDayAdapter,
        sickDayPort = personSickDayAdapter,
        leaveDayPort = personLeaveDayAdapter,
        eventPort = personEventAdapter,
    )
}
