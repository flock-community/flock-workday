package community.flock.eco.workday.application.todo.domain.model

import java.util.UUID

/** Something of [personName] that waits for approval: [id] is the code of the day or the id of the expense. */
data class Todo(
    val id: String,
    val type: TodoType,
    val personId: UUID,
    val personName: String,
    val description: String,
)

// The todos of one person are listed in this order
enum class TodoType {
    WORKDAY,
    SICKDAY,
    HOLIDAY,
    PAID_PARENTAL_LEAVE,
    UNPAID_PARENTAL_LEAVE,
    EXPENSE,
    PLUSDAY,
    PAID_LEAVE,
    UNASSIGNED_DAY,
}

/** What a todo is about; someone sees the todos of the kinds they may read. */
enum class TodoSource {
    LEAVE_DAY,
    SICK_DAY,
    WORK_DAY,
    EXPENSE,
    UNASSIGNED_DAY,
}
