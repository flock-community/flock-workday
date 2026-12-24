package community.flock.eco.workday.application.todo.adapters.inbound.mappers

import community.flock.eco.workday.application.todo.domain.model.Todo
import community.flock.eco.workday.application.todo.domain.model.TodoType
import community.flock.eco.workday.api.model.Todo as TodoApi
import community.flock.eco.workday.api.model.TodoType as TodoTypeApi
import community.flock.eco.workday.api.model.UUID as UUIDApi

fun Todo.produce(): TodoApi =
    TodoApi(
        id = UUIDApi(id),
        personId = UUIDApi(personId.toString()),
        personName = personName,
        todoType = type.produce(),
        description = description,
    )

private fun TodoType.produce(): TodoTypeApi =
    when (this) {
        TodoType.WORKDAY -> TodoTypeApi.WORKDAY
        TodoType.SICKDAY -> TodoTypeApi.SICKDAY
        TodoType.HOLIDAY -> TodoTypeApi.HOLIDAY
        TodoType.PAID_PARENTAL_LEAVE -> TodoTypeApi.PAID_PARENTAL_LEAVE
        TodoType.UNPAID_PARENTAL_LEAVE -> TodoTypeApi.UNPAID_PARENTAL_LEAVE
        TodoType.EXPENSE -> TodoTypeApi.EXPENSE
        TodoType.PLUSDAY -> TodoTypeApi.PLUSDAY
        TodoType.PAID_LEAVE -> TodoTypeApi.PAID_LEAVE
        TodoType.UNASSIGNED_DAY -> TodoTypeApi.UNASSIGNED_DAY
    }
