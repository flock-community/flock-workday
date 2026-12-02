package community.flock.eco.workday.application.budget.config

import community.flock.eco.workday.application.budget.domain.services.BudgetSummaryService
import community.flock.eco.workday.application.contract.adapters.outbound.database.ContractPersistenceAdapter
import community.flock.eco.workday.application.event.adapters.outbound.database.EventPersistenceAdapter
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class BudgetConfiguration {
    @Bean
    fun budgetSummaryService(
        contractPersistenceAdapter: ContractPersistenceAdapter,
        eventPersistenceAdapter: EventPersistenceAdapter,
        hackDayAbsenceService: HackDayAbsenceService,
    ) = BudgetSummaryService(
        contractRepository = contractPersistenceAdapter,
        eventRepository = eventPersistenceAdapter,
        hackDayAbsenceService = hackDayAbsenceService,
    )
}
