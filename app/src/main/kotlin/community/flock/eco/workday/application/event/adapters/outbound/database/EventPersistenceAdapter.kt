package community.flock.eco.workday.application.event.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.locked
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomainPageOf
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.event.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.event.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventAttendance
import community.flock.eco.workday.application.event.domain.model.EventPerson
import community.flock.eco.workday.application.event.domain.model.EventType
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import community.flock.eco.workday.application.event.domain.ports.PersonPort
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.event.adapters.outbound.database.model.Event as EventEntity
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventDay as EventDayEntity

// An attendance refers to its person by id only: the persons come from the person slice, through
// the person port of the event slice, loaded in one go for a list of events or attendances.
@Component
@Transactional
class EventPersistenceAdapter(
    private val eventRepository: EventRepository,
    private val eventDayRepository: EventDayRepository,
    private val eventRatingRepository: EventRatingRepository,
    private val personPort: PersonPort,
    private val entityManager: EntityManager,
) : EventPersistencePort {
    override fun findAll(pageable: Pageable): Page<Event> =
        eventRepository
            .findAll(pageable.toEntity())
            .toDomainPageOf { it.toDomain() }

    override fun findByCode(code: String): Event? =
        eventRepository
            .findByCode(code)
            .toNullable()
            ?.toDomain()

    override fun findByCodeForUpdate(code: String): Event? =
        eventRepository
            .findByCode(code)
            .toNullable()
            ?.let(entityManager::locked)
            ?.toDomain()

    override fun findAllByFromBetween(
        from: LocalDate,
        to: LocalDate,
    ): List<Event> =
        eventRepository
            .findAllByFromBetween(from, to)
            .toList()
            .toDomain()

    override fun findAllByFromBetween(
        from: LocalDate,
        to: LocalDate,
        pageable: Pageable,
    ): Page<Event> =
        eventRepository
            .findAllByFromBetween(from, to, pageable.toEntity())
            .toDomainPageOf { it.toDomain() }

    override fun findAllAttendedByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Event> {
        val person = personPort.findByUuid(personUuid) ?: return emptyList()
        return eventDayRepository
            .findAllActiveByPerson(from, to, person.internalId)
            .map { it.event }
            .distinctBy { it.id }
            .toDomain()
    }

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
    ): List<EventAttendance> {
        val person = personPort.findByUuid(personUuid) ?: return emptyList()
        return eventDayRepository
            .findAllActiveByPerson(from, to, person.internalId)
            .toAttendances()
    }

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
                eventDayRepository.save(eventDay.toEntity(entity))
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
        val personOf = personLookup(flatMap { it.event.eventDays } + this)
        val events = mutableMapOf<Long, Event>()
        return map { EventAttendance(events.getOrPut(it.event.id) { it.event.toDomain(personOf) }, it.toDomain(personOf(it.personId))) }
    }

    private fun EventEntity.toDomain(): Event = listOf(this).toDomain().single()

    /** The domain events of [this] entities, with the persons of their attendances loaded in one go. */
    private fun List<EventEntity>.toDomain(): List<Event> {
        val personOf = personLookup(flatMap { it.eventDays })
        return map { it.toDomain(personOf) }
    }

    /** The person of a person id of one of [eventDays], with all of them loaded in one go. */
    private fun personLookup(eventDays: List<EventDayEntity>): (Long) -> EventPerson {
        val persons = personPort.findAllByInternalIds(eventDays.map { it.personId }.toSet()).associateBy { it.internalId }
        return { id -> persons[id] ?: error("Person $id of an attendance not found") }
    }

    // The attendances of the event as the database has them now
    private fun EventEntity.refreshed(): EventEntity =
        also {
            entityManager.flush()
            entityManager.refresh(it)
        }
}
