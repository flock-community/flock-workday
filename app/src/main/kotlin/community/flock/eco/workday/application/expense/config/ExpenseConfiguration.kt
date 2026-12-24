package community.flock.eco.workday.application.expense.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.expense.adapters.outbound.audit.ExpenseAuditAdapter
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
        expenseAuditAdapter: ExpenseAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = ExpenseService(
        expenseRepository = expenseRepository,
        applicationEventPublisher = applicationEventPublisher,
        personPort = expensePersonAdapter,
        audit = expenseAuditAdapter,
        transaction = transactionAdapter,
    )

    @Bean
    fun costExpenseService(
        costExpensePersistenceAdapter: CostExpensePersistenceAdapter,
        applicationEventPublisher: ApplicationEventPublisherPort,
        costExpenseMailService: CostExpenseMailService,
        expenseAuditAdapter: ExpenseAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = CostExpenseService(
        costExpenseRepository = costExpensePersistenceAdapter,
        applicationEventPublisher = applicationEventPublisher,
        costExpenseMailService = costExpenseMailService,
        audit = expenseAuditAdapter,
        transaction = transactionAdapter,
    )

    @Bean
    fun travelExpenseService(
        travelExpensePersistenceAdapter: TravelExpensePersistenceAdapter,
        applicationEventPublisher: ApplicationEventPublisherPort,
        travelExpenseMailService: TravelExpenseMailService,
        expenseAuditAdapter: ExpenseAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = TravelExpenseService(
        travelExpenseRepository = travelExpensePersistenceAdapter,
        applicationEventPublisher = applicationEventPublisher,
        travelExpenseMailService = travelExpenseMailService,
        audit = expenseAuditAdapter,
        transaction = transactionAdapter,
    )
}
