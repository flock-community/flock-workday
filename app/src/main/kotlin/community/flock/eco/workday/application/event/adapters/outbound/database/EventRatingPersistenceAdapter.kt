package community.flock.eco.workday.application.event.adapters.outbound.database

import community.flock.eco.workday.application.event.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventRating
import community.flock.eco.workday.application.event.domain.ports.EventRatingPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import community.flock.eco.workday.application.event.adapters.outbound.database.model.Event as EventEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventRating as EventRatingEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity

@Component
@Transactional
class EventRatingPersistenceAdapter(
    private val eventRatingRepository: EventRatingRepository,
    private val entityManager: EntityManager,
) : EventRatingPersistencePort {
    override fun findByEventCode(eventCode: String): List<EventRating> =
        eventRatingRepository
            .findByEventCode(eventCode)
            .map { it.toDomain() }

    override fun save(
        event: Event,
        rating: EventRating,
    ): EventRating {
        eventRatingRepository.save(
            EventRatingEntity(
                event = entityManager.getReference(EventEntity::class.java, event.internalId),
                person = entityManager.getReference(PersonEntity::class.java, rating.person.internalId),
                rating = rating.rating,
            ),
        )
        return rating
    }

    override fun deleteByEventCodeAndPersonUuid(
        eventCode: String,
        personUuid: UUID,
    ) = eventRatingRepository.deleteByEventCodeAndPersonUuid(eventCode, personUuid)
}
