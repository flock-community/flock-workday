package community.flock.eco.workday.application.event.domain.ports

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventAttendance
import community.flock.eco.workday.application.event.domain.model.EventType
import java.time.LocalDate
import java.util.UUID

interface EventPersistencePort {
    fun findAll(pageable: Pageable): Page<Event>

    fun findByCode(code: String): Event?

    /** As [findByCode], locked until the end of the unit of work: what the audit trail compares a change with. */
    fun findByCodeForUpdate(code: String): Event?

    /** The events that start between [from] and [to], both included. */
    fun findAllByFromBetween(
        from: LocalDate,
        to: LocalDate,
    ): List<Event>

    fun findAllByFromBetween(
        from: LocalDate,
        to: LocalDate,
        pageable: Pageable,
    ): Page<Event>

    /** The events the person with [personUuid] attends that have at least one day between [from] and [to]. */
    fun findAllAttendedByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Event>

    /**
     * The attendances that have at least one day between [from] and [to], each with its event, as the
     * database has them: an attendance is in the result even when its event does not list it yet.
     */
    fun findAllActiveAttendances(
        from: LocalDate,
        to: LocalDate,
    ): List<EventAttendance>

    fun findAllActiveAttendancesByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<EventAttendance>

    /** Per person, by internal id, the latest start of an event of [type] that the person attends. */
    fun findLastDatePerPersonByEventType(type: EventType): Map<Long, LocalDate>

    /**
     * Saves [event] (a new one has internal id 0) and makes its attendances what [Event.eventDays] says,
     * as one unit of work: new ones (internal id 0) are added, the ones left out are removed.
     */
    fun save(event: Event): Event

    /** Makes the attendances of the existing [event] what [Event.eventDays] says, as [save] does; the event itself stays as it is. */
    fun saveEventDays(event: Event): Event

    /** Deletes the event with its attendances and ratings, as one unit of work. */
    fun deleteByCode(code: String)
}
