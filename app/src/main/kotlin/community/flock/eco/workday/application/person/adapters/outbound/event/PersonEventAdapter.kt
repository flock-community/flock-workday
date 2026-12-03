package community.flock.eco.workday.application.person.adapters.outbound.event

import community.flock.eco.workday.application.event.domain.model.EventAttendance
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.person.domain.model.ReportAttendance
import community.flock.eco.workday.application.person.domain.model.ReportPerson
import community.flock.eco.workday.application.person.domain.ports.EventPort
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The person slice takes the event attendances from the domain service of the event slice
@Component
class PersonEventAdapter(
    private val eventService: EventService,
) : EventPort {
    override fun findAllActiveAttendances(
        from: LocalDate,
        to: LocalDate,
    ): List<ReportAttendance> = eventService.findAllActiveAttendances(from, to).map { it.toReportAttendance() }

    override fun findAllActiveAttendancesByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<ReportAttendance> = eventService.findAllActiveAttendancesByPerson(from, to, personUuid).map { it.toReportAttendance() }

    private fun EventAttendance.toReportAttendance(): ReportAttendance =
        ReportAttendance(
            person = eventDay.person.let { ReportPerson(it.uuid, it.firstname, it.lastname, it.active) },
            from = eventDay.from,
            to = eventDay.to,
            hours = eventDay.hours,
            days = eventDay.days,
        )
}
