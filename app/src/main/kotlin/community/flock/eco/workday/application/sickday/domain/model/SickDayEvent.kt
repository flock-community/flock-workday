package community.flock.eco.workday.application.sickday.domain.model

import community.flock.eco.workday.application.common.domain.model.Event

sealed interface SickDayEvent : Event {
    val sickDay: SickDay
}

data class CreateSickDayEvent(
    override val sickDay: SickDay,
) : SickDayEvent

data class UpdateSickDayEvent(
    override val sickDay: SickDay,
) : SickDayEvent
