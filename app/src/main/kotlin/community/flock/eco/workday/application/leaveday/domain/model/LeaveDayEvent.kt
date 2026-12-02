package community.flock.eco.workday.application.leaveday.domain.model

import community.flock.eco.workday.application.common.domain.model.Event

sealed interface LeaveDayEvent : Event {
    val leaveDay: LeaveDay
}

data class CreateLeaveDayEvent(
    override val leaveDay: LeaveDay,
) : LeaveDayEvent

data class UpdateLeaveDayEvent(
    override val leaveDay: LeaveDay,
) : LeaveDayEvent
