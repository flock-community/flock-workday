package community.flock.eco.workday.application.todo.config

import community.flock.eco.workday.application.expense.adapters.outbound.database.ExpensePersistenceAdapter
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter
import community.flock.eco.workday.application.sickday.adapters.outbound.database.SickDayPersistenceAdapter
import community.flock.eco.workday.application.todo.domain.services.TodoService
import community.flock.eco.workday.application.workday.adapters.outbound.database.WorkDayPersistenceAdapter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class TodoConfiguration {
    @Bean
    fun todoService(
        leaveDayPersistenceAdapter: LeaveDayPersistenceAdapter,
        sickDayPersistenceAdapter: SickDayPersistenceAdapter,
        workDayPersistenceAdapter: WorkDayPersistenceAdapter,
        expensePersistenceAdapter: ExpensePersistenceAdapter,
    ) = TodoService(
        leaveDayRepository = leaveDayPersistenceAdapter,
        sickDayRepository = sickDayPersistenceAdapter,
        workDayRepository = workDayPersistenceAdapter,
        expenseRepository = expensePersistenceAdapter,
    )
}
