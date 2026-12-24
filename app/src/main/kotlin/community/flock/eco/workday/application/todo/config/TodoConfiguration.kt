package community.flock.eco.workday.application.todo.config

import community.flock.eco.workday.application.todo.adapters.outbound.expense.TodoExpenseAdapter
import community.flock.eco.workday.application.todo.adapters.outbound.leaveday.TodoLeaveDayAdapter
import community.flock.eco.workday.application.todo.adapters.outbound.sickday.TodoSickDayAdapter
import community.flock.eco.workday.application.todo.adapters.outbound.unassignedday.TodoUnassignedDayAdapter
import community.flock.eco.workday.application.todo.adapters.outbound.workday.TodoWorkDayAdapter
import community.flock.eco.workday.application.todo.domain.services.TodoService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class TodoConfiguration {
    @Bean
    fun todoService(
        todoLeaveDayAdapter: TodoLeaveDayAdapter,
        todoSickDayAdapter: TodoSickDayAdapter,
        todoWorkDayAdapter: TodoWorkDayAdapter,
        todoExpenseAdapter: TodoExpenseAdapter,
        todoUnassignedDayAdapter: TodoUnassignedDayAdapter,
    ) = TodoService(
        leaveDayPort = todoLeaveDayAdapter,
        sickDayPort = todoSickDayAdapter,
        workDayPort = todoWorkDayAdapter,
        expensePort = todoExpenseAdapter,
        unassignedDayPort = todoUnassignedDayAdapter,
    )
}
