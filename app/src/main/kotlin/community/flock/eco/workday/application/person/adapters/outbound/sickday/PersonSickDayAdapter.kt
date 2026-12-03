package community.flock.eco.workday.application.person.adapters.outbound.sickday

import community.flock.eco.workday.application.person.domain.model.ReportPerson
import community.flock.eco.workday.application.person.domain.model.ReportSickDay
import community.flock.eco.workday.application.person.domain.ports.SickDayPort
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

// The person slice takes the sick days from the domain service of the sickday slice
@Component
class PersonSickDayAdapter(
    private val sickDayService: SickDayService,
) : SickDayPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<ReportSickDay> = sickDayService.findAllActive(from, to).map { it.toReportSickDay() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<ReportSickDay> = sickDayService.findAllActiveByPerson(from, to, personUuid).map { it.toReportSickDay() }

    private fun SickDay.toReportSickDay(): ReportSickDay =
        ReportSickDay(
            code = code,
            person = person?.let { ReportPerson(it.uuid, it.firstname, it.lastname, it.active) },
            status = status,
            from = from,
            to = to,
            hours = hours,
            days = days,
        )
}
