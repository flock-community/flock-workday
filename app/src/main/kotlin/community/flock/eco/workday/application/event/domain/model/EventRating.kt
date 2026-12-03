package community.flock.eco.workday.application.event.domain.model

/** What [person] thought of the event with [eventCode]. */
data class EventRating(
    val eventCode: String,
    val person: EventPerson,
    val rating: Int,
)
