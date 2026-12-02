package community.flock.eco.workday.application.event.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPage
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.event.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.event.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventAttendance
import community.flock.eco.workday.application.event.domain.model.EventType
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.event.adapters.outbound.database.model.Event as EventEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventDay as EventDayEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity

@Component
@Transactional
class EventPersistenceAdapter(
    private val eventRepository: EventRepository,
    private val eventDayRepository: EventDayRepository,
    private val eventRatingRepository: EventRatingRepository,
    private val entityManager: EntityManager,
) : EventPersistencePort {
    override fun findAll(pageable: Pageable): Page<Event> =
        eventRepository
            .findAll(pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findByCode(code: String): Event? =
        eventRepository
            .findByCode(code)
            .toNullable()
            ?.toDomain()

    override fun findAllByFromBetween(
        from: LocalDate,
        to: LocalDate,
    ): List<Event> =
        eventRepository
            .findAllByFromBetween(from, to)
            .map { it.toDomain() }

    override fun findAllByFromBetween(
        from: LocalDate,
        to: LocalDate,
        pageable: Pageable,
    ): Page<Event> =
        eventRepository
            .findAllByFromBetween(from, to, pageable.toEntity())
            .toDomainPage { toDomain() }

    override fun findAllAttendedByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Event> =
        eventDayRepository
            .findAllActiveByPerson(from, to, personUuid)
            .map { it.event }
            .distinctBy { it.id }
            .map { it.toDomain() }

    override fun findAllActiveAttendances(
        from: LocalDate,
        to: LocalDate,
    ): List<EventAttendance> =
        eventDayRepository
            .findAllActive(from, to)
            .toAttendances()

    override fun findAllActiveAttendancesByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<EventAttendance> =
        eventDayRepository
            .findAllActiveByPerson(from, to, personUuid)
            .toAttendances()

    override fun findLastDatePerPersonByEventType(type: EventType): Map<Long, LocalDate> =
        eventDayRepository
            .findLastDatePerPersonByEventType(type.toEntity())
            .associate { it.personId to it.lastDate }

    override fun save(event: Event): Event {
        val saved = eventRepository.save(event.toEntity())
        saveEventDays(event, saved)
        return saved.refreshed().toDomain()
    }

    override fun saveEventDays(event: Event): Event {
        val existing = eventRepository.findByCode(event.code).toNullable() ?: error("Cannot find event: ${event.code}")
        saveEventDays(event, existing)
        return existing.refreshed().toDomain()
    }

    override fun deleteByCode(code: String) {
        eventRatingRepository.deleteByEventCode(code)
        eventDayRepository.deleteByEventCode(code)
        eventRepository.deleteByCode(code)
    }

    // An attendance that stays is changed in place: only its hours, days, cost and budget category can differ.
    private fun saveEventDays(
        event: Event,
        entity: EventEntity,
    ) {
        val existing = eventDayRepository.findAllByEventCode(entity.code)
        val kept = event.eventDays.map { it.internalId }.toSet()
        eventDayRepository.deleteAll(existing.filter { it.id !in kept })
        val existingById = existing.associateBy { it.id }
        event.eventDays.forEach { eventDay ->
            val current = existingById[eventDay.internalId]
            if (current == null) {
                val person = entityManager.getReference(PersonEntity::class.java, eventDay.person.internalId)
                eventDayRepository.save(eventDay.toEntity(person, entity))
            } else {
                current.hours = eventDay.hours
                current.cost = eventDay.cost
                current.budgetCategory = eventDay.budgetCategory?.toEntity()
                val days = current.days
                if (days != null && eventDay.days != null && days.size == eventDay.days.size) {
                    eventDay.days.forEachIndexed { index, hours -> days[index] = hours }
                }
            }
        }
    }

    // In the order of the query. An event is mapped once, however many of its attendances are in the list.
    private fun List<EventDayEntity>.toAttendances(): List<EventAttendance> {
        val events = mutableMapOf<Long, Event>()
        return map { EventAttendance(events.getOrPut(it.event.id) { it.event.toDomain() }, it.toDomain()) }
    }

    // The attendances of the event as the database has them now
    private fun EventEntity.refreshed(): EventEntity =
        also {
            entityManager.flush()
            entityManager.refresh(it)
        }
}
