package community.flock.eco.workday.application.person.config

import community.flock.eco.workday.application.contract.adapters.outbound.database.ContractPersistenceAdapter
import community.flock.eco.workday.application.event.adapters.outbound.database.EventPersistenceAdapter
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter
import community.flock.eco.workday.application.person.domain.services.PersonReportService
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.sickday.adapters.outbound.database.SickDayPersistenceAdapter
import community.flock.eco.workday.application.user.adapters.outbound.database.UserPersistenceAdapter
import community.flock.eco.workday.application.workday.adapters.outbound.database.WorkDayPersistenceAdapter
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

    @Bean
    fun personReportService(
        contractPersistenceAdapter: ContractPersistenceAdapter,
        workDayPersistenceAdapter: WorkDayPersistenceAdapter,
        sickDayPersistenceAdapter: SickDayPersistenceAdapter,
        leaveDayPersistenceAdapter: LeaveDayPersistenceAdapter,
        eventPersistenceAdapter: EventPersistenceAdapter,
    ) = PersonReportService(
        contractRepository = contractPersistenceAdapter,
        workDayRepository = workDayPersistenceAdapter,
        sickDayRepository = sickDayPersistenceAdapter,
        leaveDayRepository = leaveDayPersistenceAdapter,
        eventRepository = eventPersistenceAdapter,
    )
}
