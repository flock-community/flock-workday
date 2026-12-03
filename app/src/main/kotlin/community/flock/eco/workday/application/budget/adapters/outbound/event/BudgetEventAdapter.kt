package community.flock.eco.workday.application.budget.adapters.outbound.event

import community.flock.eco.workday.application.budget.domain.ports.EventPort
import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.HackDayAbsence
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The budget slice takes the event attendances and missed hack days from the domain services of the event slice
@Component
class BudgetEventAdapter(
    private val eventService: EventService,
    private val hackDayAbsenceService: HackDayAbsenceService,
) : EventPort {
    override fun findAllAttendedByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<Event> = eventService.findAllAttendedByPerson(from, to, personUuid)

    override fun findAllByYearAndPerson(
        year: Int,
        personId: UUID,
    ): List<HackDayAbsence> = hackDayAbsenceService.findAllByYearAndPerson(year, personId)
}
