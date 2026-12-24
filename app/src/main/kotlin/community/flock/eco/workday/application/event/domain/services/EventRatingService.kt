package community.flock.eco.workday.application.event.domain.services

import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.event.domain.model.EventRating
import community.flock.eco.workday.application.event.domain.model.EventRatingForm
import community.flock.eco.workday.application.event.domain.ports.AuditPort
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import community.flock.eco.workday.application.event.domain.ports.EventRatingPersistencePort
import community.flock.eco.workday.application.event.domain.ports.PersonPort
import java.util.UUID

class EventRatingService(
    private val eventRatingRepository: EventRatingPersistencePort,
    private val eventRepository: EventPersistencePort,
    private val personPort: PersonPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    // The event is locked while one of its ratings changes: a new rating has no row to lock yet
    fun create(form: EventRatingForm): EventRating =
        transaction.inTransaction {
            val person = personPort.findByUuid(form.personId) ?: error("Cannot find person")
            val event = eventRepository.findByCodeForUpdate(form.eventCode) ?: error("Cannot find event")
            val existing = findByEventCode(event.code).find { it.person.uuid == person.uuid }
            eventRatingRepository
                .save(event, EventRating(eventCode = event.code, person = person, rating = form.rating))
                .also { audit.recordRating(old = existing, new = it) }
        }

    fun findByEventCode(eventCode: String): List<EventRating> = eventRatingRepository.findByEventCode(eventCode)

    fun deleteByEventCodeAndPersonUuid(
        eventCode: String,
        personId: UUID,
    ) {
        transaction.inTransaction {
            eventRepository.findByCodeForUpdate(eventCode)?.let { event ->
                val existing = findByEventCode(event.code).find { it.person.uuid == personId }
                eventRatingRepository.deleteByEventCodeAndPersonUuid(eventCode, personId)
                audit.recordRating(old = existing, new = null)
            }
        }
    }
}
