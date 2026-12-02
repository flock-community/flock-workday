package community.flock.eco.workday.application.person.adapters.outbound.event

import community.flock.eco.workday.application.event.domain.model.Event
import community.flock.eco.workday.application.event.domain.model.EventAttendance
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.person.domain.ports.EventPort
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The person slice takes the event attendances and missed hack days from the domain service of the event slice
@Component
class PersonEventAdapter(
    private val eventService: EventService,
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
}
