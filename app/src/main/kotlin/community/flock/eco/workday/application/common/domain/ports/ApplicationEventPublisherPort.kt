package community.flock.eco.workday.application.common.domain.ports

import community.flock.eco.workday.application.common.domain.model.Event

fun interface ApplicationEventPublisherPort {
    fun publishEvent(event: Event)
}
