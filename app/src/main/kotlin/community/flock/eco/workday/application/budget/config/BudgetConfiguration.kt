package community.flock.eco.workday.application.budget.config

import community.flock.eco.workday.application.budget.domain.services.BudgetSummaryService
import community.flock.eco.workday.application.contract.domain.services.ContractService
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class BudgetConfiguration {
    @Bean
    fun budgetSummaryService(
        contractService: ContractService,
        eventService: EventService,
        hackDayAbsenceService: HackDayAbsenceService,
    ) = BudgetSummaryService(
        contractService = contractService,
        eventService = eventService,
        hackDayAbsenceService = hackDayAbsenceService,
    )
}
