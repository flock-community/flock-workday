package community.flock.eco.workday.application.person.domain.ports

import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventAttendance
import java.time.LocalDate
import java.util.UUID

/** The event attendances and missed hack days of the event slice, as the person slice uses them. */
interface EventPort {
    /** The attendances, each with its event, of the events that have at least one day between [from] and [to]. */
    fun findAllActiveAttendances(
        from: LocalDate,
        to: LocalDate,
    ): List<EventAttendance>

    /** Those of the attendances between [from] and [to] of the person with [personUuid]. */
    fun findAllActiveAttendancesByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<EventAttendance>
}
