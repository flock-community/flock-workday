package community.flock.eco.workday.application.person.config

import community.flock.eco.workday.application.contract.domain.services.ContractService
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter
import community.flock.eco.workday.application.person.domain.services.PersonReportService
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import community.flock.eco.workday.application.user.domain.services.UserService
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class PersonConfiguration {
    @Bean
    fun personService(
        personPersistenceAdapter: PersonPersistenceAdapter,
        userService: UserService,
    ) = PersonService(
        personRepository = personPersistenceAdapter,
        userService = userService,
    )

    @Bean
    fun personReportService(
        contractService: ContractService,
        workDayService: WorkDayService,
        sickDayService: SickDayService,
        leaveDayService: LeaveDayService,
        eventService: EventService,
    ) = PersonReportService(
        contractService = contractService,
        workDayService = workDayService,
        sickDayService = sickDayService,
        leaveDayService = leaveDayService,
        eventService = eventService,
    )
}
