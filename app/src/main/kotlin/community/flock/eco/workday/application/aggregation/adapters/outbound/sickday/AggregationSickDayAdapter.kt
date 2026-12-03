package community.flock.eco.workday.application.aggregation.adapters.outbound.sickday

import community.flock.eco.workday.application.aggregation.domain.model.Person
import community.flock.eco.workday.application.aggregation.domain.model.SickDay
import community.flock.eco.workday.application.aggregation.domain.ports.SickDayPort
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.sickday.domain.model.SickDay as SickDayModel

// The aggregation slice takes the sick days from the domain service of the sickday slice
@Component
class AggregationSickDayAdapter(
    private val sickDayService: SickDayService,
) : SickDayPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<SickDay> = sickDayService.findAllActive(from, to).map { it.toSource() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<SickDay> = sickDayService.findAllActiveByPerson(from, to, personUuid).map { it.toSource() }

    private fun SickDayModel.toSource(): SickDay =
        SickDay(
            code = code,
            from = from,
            to = to,
            hours = hours,
            days = days,
            status = status,
            person = person?.let { Person(it.internalId, it.uuid, it.firstname, it.lastname, it.active) },
        )
}
