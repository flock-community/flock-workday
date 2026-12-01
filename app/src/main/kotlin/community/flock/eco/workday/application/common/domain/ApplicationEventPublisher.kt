package community.flock.eco.workday.application.common.domain

fun interface ApplicationEventPublisher {
    fun publishEvent(event: Event)
}
