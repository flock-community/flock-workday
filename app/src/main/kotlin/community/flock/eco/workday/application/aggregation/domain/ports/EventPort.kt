package community.flock.eco.workday.application.aggregation.domain.ports

import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventAttendance
import community.flock.eco.workday.application.event.domain.model.HackDayAbsence
import java.time.LocalDate
import java.util.UUID

/** The event attendances and missed hack days of the event slice, as the aggregation slice uses them. */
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

    /** The hack days missed in [year], per person, because of holiday or sickness. */
    fun findAllByYear(year: Int): List<HackDayAbsence>

    /** The hack days the person with [personId] missed in [year] because of holiday or sickness. */
    fun findAllByYearAndPerson(
        year: Int,
        personId: UUID,
    ): List<HackDayAbsence>
}
