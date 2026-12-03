package community.flock.eco.workday.application.person.adapters.outbound.workday

import community.flock.eco.workday.application.person.domain.model.ReportPerson
import community.flock.eco.workday.application.person.domain.model.ReportWorkDay
import community.flock.eco.workday.application.person.domain.ports.WorkDayPort
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The person slice takes the work days from the domain service of the workday slice
@Component
class PersonWorkDayAdapter(
    private val workDayService: WorkDayService,
) : WorkDayPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<ReportWorkDay> = workDayService.findAllActive(from, to).map { it.toReportWorkDay() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<ReportWorkDay> = workDayService.findAllActiveByPerson(from, to, personUuid).map { it.toReportWorkDay() }

    private fun WorkDay.toReportWorkDay(): ReportWorkDay =
        ReportWorkDay(
            person = assignment.person.let { ReportPerson(it.uuid, it.firstname, it.lastname, it.active) },
            hourlyRate = assignment.hourlyRate,
            status = status,
            from = from,
            to = to,
            hours = hours,
            days = days,
        )
}
