package community.flock.eco.workday.application.todo.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.GetTodoAll
import community.flock.eco.workday.application.common.authority.Authority
import community.flock.eco.workday.application.expense.authority.ExpenseAuthority
import community.flock.eco.workday.application.leaveday.authority.LeaveDayAuthority
import community.flock.eco.workday.application.sickday.authority.SickdayAuthority
import community.flock.eco.workday.application.todo.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.todo.domain.model.TodoSource
import community.flock.eco.workday.application.todo.domain.services.TodoService
import community.flock.eco.workday.application.unassignedday.authority.UnassignedDayAuthority
import community.flock.eco.workday.application.workday.authority.WorkDayAuthority
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.RestController

@RestController
class TodoController(
    private val todoService: TodoService,
) : GetTodoAll.Handler {
    @PreAuthorize("hasAuthority('TodoAuthority.READ')")
    override suspend fun getTodoAll(request: GetTodoAll.Request): GetTodoAll.Response<*> {
        val authentication = SecurityContextHolder.getContext().authentication
        val sources =
            mapOf<Authority, TodoSource>(
                LeaveDayAuthority.READ to TodoSource.LEAVE_DAY,
                SickdayAuthority.READ to TodoSource.SICK_DAY,
                WorkDayAuthority.READ to TodoSource.WORK_DAY,
                ExpenseAuthority.READ to TodoSource.EXPENSE,
                UnassignedDayAuthority.READ to TodoSource.UNASSIGNED_DAY,
            ).filter { authentication.hasAuthority(it.key) }
                .values
                .toSet()

        return GetTodoAll.Response200(todoService.findAll(sources).map { it.produce() })
    }

    private fun Authentication.hasAuthority(authority: Authority) =
        this.authorities
            .map { it.authority }
            .contains(authority.toName())
}
