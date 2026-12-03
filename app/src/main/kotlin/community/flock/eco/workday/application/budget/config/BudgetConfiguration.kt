package community.flock.eco.workday.application.budget.config

import community.flock.eco.workday.application.budget.adapters.outbound.contract.BudgetContractAdapter
import community.flock.eco.workday.application.budget.adapters.outbound.event.BudgetEventAdapter
import community.flock.eco.workday.application.budget.domain.services.BudgetSummaryService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class BudgetConfiguration {
    @Bean
    fun budgetSummaryService(
        budgetContractAdapter: BudgetContractAdapter,
        budgetEventAdapter: BudgetEventAdapter,
    ) = BudgetSummaryService(
        contractPort = budgetContractAdapter,
        eventPort = budgetEventAdapter,
    )
}
