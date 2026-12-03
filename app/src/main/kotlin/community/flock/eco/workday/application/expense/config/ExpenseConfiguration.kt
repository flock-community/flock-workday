package community.flock.eco.workday.application.expense.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.expense.adapters.outbound.database.CostExpensePersistenceAdapter
import community.flock.eco.workday.application.expense.adapters.outbound.database.ExpensePersistenceAdapter
import community.flock.eco.workday.application.expense.adapters.outbound.database.TravelExpensePersistenceAdapter
import community.flock.eco.workday.application.expense.adapters.outbound.mail.CostExpenseMailService
import community.flock.eco.workday.application.expense.adapters.outbound.mail.TravelExpenseMailService
import community.flock.eco.workday.application.expense.adapters.outbound.person.ExpensePersonAdapter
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
        applicationEventPublisher: ApplicationEventPublisherPort,
        expensePersonAdapter: ExpensePersonAdapter,
    ) = ExpenseService(
        expenseRepository = expenseRepository,
        applicationEventPublisher = applicationEventPublisher,
        personPort = expensePersonAdapter,
    )

    @Bean
    fun costExpenseService(
        costExpensePersistenceAdapter: CostExpensePersistenceAdapter,
        applicationEventPublisher: ApplicationEventPublisherPort,
        costExpenseMailService: CostExpenseMailService,
    ) = CostExpenseService(
        costExpenseRepository = costExpensePersistenceAdapter,
        applicationEventPublisher = applicationEventPublisher,
        costExpenseMailService = costExpenseMailService,
    )

    @Bean
    fun travelExpenseService(
        travelExpensePersistenceAdapter: TravelExpensePersistenceAdapter,
        applicationEventPublisher: ApplicationEventPublisherPort,
        travelExpenseMailService: TravelExpenseMailService,
    ) = TravelExpenseService(
        travelExpenseRepository = travelExpensePersistenceAdapter,
        applicationEventPublisher = applicationEventPublisher,
        travelExpenseMailService = travelExpenseMailService,
    )
}
