package community.flock.eco.workday.application.event.adapters.outbound.database

import community.flock.eco.workday.application.event.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventRating
import community.flock.eco.workday.application.event.domain.ports.EventRatingPersistencePort
import community.flock.eco.workday.application.event.domain.ports.PersonPort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import community.flock.eco.workday.application.event.adapters.outbound.database.model.Event as EventEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventRating as EventRatingEntity

@Component
@Transactional
class EventRatingPersistenceAdapter(
    private val eventRatingRepository: EventRatingRepository,
    private val personPort: PersonPort,
    private val entityManager: EntityManager,
) : EventRatingPersistencePort {
    override fun findByEventCode(eventCode: String): List<EventRating> {
        val ratings = eventRatingRepository.findByEventCode(eventCode).toList()
        val persons = personPort.findAllByInternalIds(ratings.map { it.personId }.toSet()).associateBy { it.internalId }
        return ratings.map { it.toDomain(persons.getValue(it.personId)) }
    }

    override fun save(
        event: Event,
        rating: EventRating,
    ): EventRating {
        eventRatingRepository.save(
            EventRatingEntity(
                event = entityManager.getReference(EventEntity::class.java, event.internalId),
                personId = rating.person.internalId,
                rating = rating.rating,
            ),
        )
        return rating
    }

    override fun deleteByEventCodeAndPersonUuid(
        eventCode: String,
        personUuid: UUID,
    ) {
        personPort.findByUuid(personUuid)?.let { eventRatingRepository.deleteByEventCodeAndPersonId(eventCode, it.internalId) }
    }
}
