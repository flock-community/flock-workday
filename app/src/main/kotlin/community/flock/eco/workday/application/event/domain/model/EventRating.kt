package community.flock.eco.workday.application.event.domain.model

import community.flock.eco.workday.application.person.domain.model.Person

/** What [person] thought of the event with [eventCode]. */
data class EventRating(
    val eventCode: String,
    val person: Person,
    val rating: Int,
)
