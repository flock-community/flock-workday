package community.flock.eco.workday.application.expense.config

import community.flock.eco.workday.application.common.domain.ApplicationEventPublisher
import community.flock.eco.workday.application.expense.domain.CostExpenseService
import community.flock.eco.workday.application.expense.domain.ExpenseService
import community.flock.eco.workday.application.expense.domain.TravelExpenseService
import community.flock.eco.workday.application.expense.repository.CostExpensePersistenceAdapter
import community.flock.eco.workday.application.expense.repository.ExpensePersistenceAdapter
import community.flock.eco.workday.application.expense.repository.TravelExpensePersistenceAdapter
import community.flock.eco.workday.application.expense.service.CostExpenseMailService
import community.flock.eco.workday.application.expense.service.TravelExpenseMailService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ExpenseConfiguration {
    @Bean
    fun expenseService(
        expenseRepository: ExpensePersistenceAdapter,
        applicationEventPublisher: ApplicationEventPublisher,
    ) = ExpenseService(
        expenseRepository = expenseRepository,
        applicationEventPublisher = applicationEventPublisher,
    )

    @Bean
    fun costExpenseService(
        costExpensePersistenceAdapter: CostExpensePersistenceAdapter,
        applicationEventPublisher: ApplicationEventPublisher,
        costExpenseMailService: CostExpenseMailService,
    ) = CostExpenseService(
        costExpenseRepository = costExpensePersistenceAdapter,
        applicationEventPublisher = applicationEventPublisher,
        costExpenseMailService = costExpenseMailService,
    )

    @Bean
    fun travelExpenseService(
        travelExpensePersistenceAdapter: TravelExpensePersistenceAdapter,
        applicationEventPublisher: ApplicationEventPublisher,
        travelExpenseMailService: TravelExpenseMailService,
    ) = TravelExpenseService(
        travelExpenseRepository = travelExpensePersistenceAdapter,
        applicationEventPublisher = applicationEventPublisher,
        travelExpenseMailService = travelExpenseMailService,
    )
}
