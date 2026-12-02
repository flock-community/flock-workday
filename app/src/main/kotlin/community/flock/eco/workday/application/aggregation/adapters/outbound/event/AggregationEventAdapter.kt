package community.flock.eco.workday.application.aggregation.adapters.outbound.event

import community.flock.eco.workday.application.aggregation.domain.ports.EventPort
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventAttendance
import community.flock.eco.workday.application.event.domain.model.HackDayAbsence
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The aggregation slice takes the event attendances and missed hack days from the domain services of the event slice
@Component
class AggregationEventAdapter(
    private val eventService: EventService,
    private val hackDayAbsenceService: HackDayAbsenceService,
) : EventPort {
    override fun findAllActiveAttendances(
        from: LocalDate,
        to: LocalDate,
    ): List<EventAttendance> = eventService.findAllActiveAttendances(from, to)

    override fun findAllActiveAttendancesByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<EventAttendance> = eventService.findAllActiveAttendancesByPerson(from, to, personUuid)

    override fun findAllByYear(year: Int): List<HackDayAbsence> = hackDayAbsenceService.findAllByYear(year)

    override fun findAllByYearAndPerson(
        year: Int,
        personId: UUID,
    ): List<HackDayAbsence> = hackDayAbsenceService.findAllByYearAndPerson(year, personId)
}
