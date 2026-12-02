package community.flock.eco.workday.application.todo.config

import community.flock.eco.workday.application.expense.domain.services.ExpenseService
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import community.flock.eco.workday.application.todo.domain.services.TodoService
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class TodoConfiguration {
    @Bean
    fun todoService(
        leaveDayService: LeaveDayService,
        sickDayService: SickDayService,
        workDayService: WorkDayService,
        expenseService: ExpenseService,
    ) = TodoService(
        leaveDayService = leaveDayService,
        sickDayService = sickDayService,
        workDayService = workDayService,
        expenseService = expenseService,
    )
}
