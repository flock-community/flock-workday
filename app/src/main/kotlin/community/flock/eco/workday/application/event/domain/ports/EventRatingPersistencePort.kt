package community.flock.eco.workday.application.event.domain.ports

import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventRating
import java.util.UUID

interface EventRatingPersistencePort {
    fun findByEventCode(eventCode: String): List<EventRating>

    /** Saves the [rating] of [event]; a person has one rating per event, so a second one replaces the first. */
    fun save(
        event: Event,
        rating: EventRating,
    ): EventRating

    fun deleteByEventCodeAndPersonUuid(
        eventCode: String,
        personUuid: UUID,
    )
}
