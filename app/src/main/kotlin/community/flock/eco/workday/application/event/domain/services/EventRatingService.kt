package community.flock.eco.workday.application.event.domain.services

import community.flock.eco.workday.application.event.domain.model.EventRating
import community.flock.eco.workday.application.event.domain.model.EventRatingForm
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import community.flock.eco.workday.application.event.domain.ports.EventRatingPersistencePort
import community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort
import java.util.UUID

class EventRatingService(
    private val eventRatingRepository: EventRatingPersistencePort,
    private val eventRepository: EventPersistencePort,
    private val personRepository: PersonPersistencePort,
) {
    fun create(form: EventRatingForm): EventRating {
        val person = personRepository.findByUuid(form.personId) ?: error("Cannot find person")
        val event = eventRepository.findByCode(form.eventCode) ?: error("Cannot find event")
        return eventRatingRepository.save(event, EventRating(eventCode = event.code, person = person, rating = form.rating))
    }

    fun findByEventCode(eventCode: String): List<EventRating> = eventRatingRepository.findByEventCode(eventCode)

    fun deleteByEventCodeAndPersonUuid(
        eventCode: String,
        personId: UUID,
    ) = eventRatingRepository.deleteByEventCodeAndPersonUuid(eventCode, personId)
}
