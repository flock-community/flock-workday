package community.flock.eco.workday.application.expense.config

import community.flock.eco.workday.application.common.domain.ApplicationEventPublisher
import community.flock.eco.workday.application.expense.adapters.outbound.database.CostExpensePersistenceAdapter
import community.flock.eco.workday.application.expense.adapters.outbound.database.ExpensePersistenceAdapter
import community.flock.eco.workday.application.expense.adapters.outbound.database.TravelExpensePersistenceAdapter
import community.flock.eco.workday.application.expense.adapters.outbound.mail.CostExpenseMailService
import community.flock.eco.workday.application.expense.adapters.outbound.mail.TravelExpenseMailService
import community.flock.eco.workday.application.expense.domain.services.CostExpenseService
import community.flock.eco.workday.application.expense.domain.services.ExpenseService
import community.flock.eco.workday.application.expense.domain.services.TravelExpenseService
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
